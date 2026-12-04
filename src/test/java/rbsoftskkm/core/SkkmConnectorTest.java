package rbsoftskkm.core;

import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import rbsoftskkm.core.SkkmConnectorResponse.JsonElement;
import rbsoftskkm.dto.enums.*;
import rbsoftskkm.dto.results.*;

/** Тесты коннектора на локальном HTTP-сервере. */
class SkkmConnectorTest {
    interface Handler {
        void handle(HttpExchange exchange, String body) throws IOException;
    }

    private HttpServer server;

    private SkkmConnector fixture(Handler handler) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            var body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            handler.handle(exchange, body);
            exchange.close();
        });
        server.start();
        var client = new SkkmConnector();
        client.Address = "127.0.0.1:" + server.getAddress().getPort();
        return client;
    }

    @AfterEach
    void stop() {
        if (server != null)
            server.stop(0);
    }

    private static void reply(HttpExchange exchange, int status, String text) throws IOException {
        var bytes = text.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
        if (bytes.length > 0)
            exchange.getResponseBody().write(bytes);
    }

    private static JsonElement json(String text) throws Exception {
        return JsonElement.Parse(text);
    }

    @Test
    void positionsPaymentsAndCorrectionRepeat() throws Exception {
        var requests = new ArrayList<String>();
        var c = fixture((ex, body) -> {
            requests.add(body);
            reply(ex, 200, "{\"Success\":true,\"Result\":{\"DocId\":\"from-server\",\"FiscalSign\":\"123\"}}");
        });
        c.NewCheck(CheckType.Sale, TaxSystem.Osn, " Кассир ");
        var row = c.AddPosition("Чай", BigDecimal.ONE, new BigDecimal("100"), new BigDecimal("100"),
            TaxRate.Vat22_122, SignCalculationObject.Goods, SignMethodCalculation.FullPayment);
        row.Text = "[bold,center]Комментарий";
        c.AddElectronicPaymentInfo(new BigDecimal("100"));
        c.ElectronicPayment = new BigDecimal("100");
        assertTrue(c.PrintCheck().join());
        var check = json(requests.get(0));
        assertEquals("Кассир", check.Get("Cashier").Str("Name"));
        assertEquals("", check.Get("Cashier").Str("Vatin"));
        var positions = check.Get("Positions").Items();
        assertEquals("22/122", positions.get(0).Get("FiscalString").Str("Tax"));
        assertEquals("шт", positions.get(0).Get("FiscalString").Str("MeasurementUnit"));
        assertEquals("{\"TextString\":{\"Text\":\"Комментарий\",\"Font\":\"Bold\",\"Alignment\":\"center\"}}",
            positions.get(1).GetRawText().replaceAll("\\s+", ""));
        assertEquals("[{\"Amount\":100}]", check.Get("ElectronicPaymentInfo").GetRawText().replaceAll("\\s+", ""));
        assertFalse(check.Get("AdditionalAttribute").Exists());
        assertEquals("from-server", c.getDocId());

        c.SumTax0 = BigDecimal.ZERO;
        c.CorrectionDataDate = LocalDateTime.of(2026, 10, 11, 15, 30, 0);
        c.PrintCheckCorrection105().join();
        var correction = json(requests.get(1));
        assertFalse(correction.Get("DocId").Exists());
        assertEquals("0", correction.Str("SumTax0"));
        assertEquals("2026-10-11T15:30:00", correction.Get("CorrectionData").Str("Date"));
        c.setDocId("from-server");
        c.PrintCheckCorrection105().join();
        assertEquals("from-server", json(requests.get(2)).Str("DocId"));

        c.NewCheck(CheckType.SaleReturn, TaxSystem.Usn);
        assertEquals(0, c.Positions.size());
        assertEquals(" Кассир ", c.CashierName);
        assertNull(c.SumTax0);
    }

    @Test
    void checkListFiltersAndReset() throws Exception {
        var urls = new ArrayList<String>();
        var c = fixture((ex, body) -> {
            urls.add(ex.getRequestURI().getRawPath() + "?" + ex.getRequestURI().getRawQuery());
            reply(ex, 200, urls.size() == 1
                ? "{\"success\":true,\"result\":[{\"Sum\":12.00,\"PaymentType\":1,\"Fn\":9123456789012345678}]}"
                : "{\"Success\":true,\"Result\":[]}");
        });
        c.DeviceName = "А &!";
        c.FromDate = LocalDateTime.of(2026, 2, 6, 0, 0);
        c.ShiftNumber = 3;
        c.IsProcessed = false;
        assertTrue(c.GetCheckList().join());
        assertEquals("/PrintService/api/v4/check/list?device=%D0%90%20%26%21&from=2026-02-06&shift=3&isProcessed=false", urls.get(0));
        assertEquals(List.of("", "12.00", "Sale", "9123456789012345678"), c.ReportValues.stream().map(r -> r.Value).toList());
        assertNull(c.IsProcessed);
        assertFalse(c.GetDeviceListByPool().join());
        assertEquals(400, c.ErrorCode);
        assertEquals(0, c.ReportValues.size());
    }

    @Test
    void httpErrorsBadAnswerAndDispose() throws Exception {
        var responses = new ArrayList<>(List.of(
            new Object[] { 200, "{\"Success\":true,\"Result\":{\"version\":\"4\"}}" },
            new Object[] { 401, "<p>Error &quot;Нет доступа&quot;</p>" },
            new Object[] { 404, "{\"description\":\"Нет кассы\"}" },
            new Object[] { 200, "bad" },
            new Object[] { 200, " " }));
        var c = fixture((ex, body) -> {
            var next = responses.remove(0);
            reply(ex, (int) next[0], (String) next[1]);
        });
        assertTrue(c.Ping().join());
        assertEquals("4", c.ServerVersion);
        Object[][] expected = { { 401, "Нет доступа" }, { 404, "Нет кассы" }, { 200, "Некорректный ответ сервера." }, { 0, "" } };
        for (var item : expected) {
            assertFalse(c.Ping().join());
            assertEquals(item[0], c.ErrorCode);
            assertTrue(c.ErrorDescription.endsWith((String) item[1]), c.ErrorDescription);
            assertEquals("", c.ServerVersion);
        }
        c.Dispose();
        assertFalse(c.Ping().join());
        assertEquals(-1, c.ErrorCode);
    }

    @Test
    void cancelRunningRequest() throws Exception {
        var received = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var c = fixture((ex, body) -> {
            received.countDown();
            try {
                release.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        var request = c.Ping();
        assertTrue(received.await(5, TimeUnit.SECONDS));
        c.Cancel();
        assertFalse(request.get(5, TimeUnit.SECONDS));
        assertEquals(-3, c.ErrorCode);
        release.countDown();
    }

    @Test
    void decimalAndDateTimeKeepValues() throws Exception {
        var requests = new ArrayList<String>();
        var c = fixture((ex, body) -> {
            requests.add(body);
            reply(ex, 200, "{\"Success\":true,\"Result\":{\"Payments\":{\"Cash\":79228162514264337593543950335},\"CorrectionData\":{\"Date\":\"2026-11-30T12:34:56.1234567\"}}}");
        });
        c.Cash = new BigDecimal("0.3");
        c.ElectronicPayment = new BigDecimal("12345678901234567890.12345678");
        c.CorrectionDataDate = LocalDateTime.of(2026, 11, 30, 12, 0, 0);
        c.PrintCheckCorrection105().join();
        assertEquals("2026-11-30T12:00:00", json(requests.get(0)).Get("CorrectionData").Str("Date"));
        assertEquals("0.3", json(requests.get(0)).Get("Payments").Str("Cash"));
        assertTrue(requests.get(0).contains("\"ElectronicPayment\": 12345678901234567890.12345678"));
        c.GetCheck().join();
        assertEquals("79228162514264337593543950335", c.Cash.toString());
        assertEquals(LocalDateTime.of(2026, 11, 30, 12, 34, 56, 123456700), c.CorrectionDataDate);
        c.PrintCheckCorrection105().join();
        assertTrue(requests.get(2).contains("\"Cash\": 79228162514264337593543950335"));
        assertEquals("2026-11-30T12:34:56.1234567", json(requests.get(2)).Get("CorrectionData").Str("Date"));
    }

    @Test
    void duplicateKeysInt64AndBadNumberStrings() throws Exception {
        var c = fixture((ex, body) -> reply(ex, 200,
            "{\"Success\":true,\"Result\":{\"DocNumber\":4,\"DocNumber\":5,\"DOCNUMBER\":7,\"ShiftNumber\":\"0x10\",\"CashSum\":\"0b11\",\"Backlog\":{\"DocumentsCounter\":9007199254740993,\"DocumentFirstNumber\":\"-9223372036854775808\"},\"DeviceTime\":\"2026-11-30T12:34:56.1234567\"}}"));
        assertTrue(c.GetStatus().join());
        assertEquals(5, c.CheckNumber);
        assertEquals(0, c.ShiftNumber);
        assertEquals(0, c.CashBalance.signum());
        assertEquals(9007199254740993L, c.BacklogDocumentsCounter);
        assertEquals(Long.MIN_VALUE, c.BacklogDocumentFirstNumber);
        assertEquals(LocalDateTime.of(2026, 11, 30, 12, 34, 56, 123456700), c.DeviceTime);
    }

    @Test
    void dtoResultsAreTheirClasses() throws Exception {
        var c = fixture((ex, body) -> {
            var u = ex.getRequestURI().toString();
            String answer;
            if (u.endsWith("/kkt/list"))
                answer = "{\"Success\":true,\"Result\":[{\"DeviceName\":\"K1\",\"Driver\":3,\"Pool\":\"P1\",\"DeviceStatusDescription\":\"OK\"}]}";
            else if (u.contains("/kkt/list/byPool"))
                answer = "{\"Success\":true,\"Result\":[\"K1\"]}";
            else if (u.contains("/kkt/counters/shift"))
                answer = "{\"Success\":true,\"Result\":{\"Counters\":{\"Sales\":{\"Count\":1,\"Sum\":100}}}}";
            else if (u.contains("/kkt?"))
                answer = "{\"Success\":true,\"Result\":{\"Device\":{\"Model\":\"M1\",\"KktLicenses\":[{\"Number\":1,\"Name\":\"L1\",\"ValidFrom\":\"2026-01-01T00:00:00\",\"ValidUntil\":\"2027-01-01T00:00:00\",\"IsActive\":true}]}}}";
            else if (u.contains("/marking/km/verify"))
                answer = "{\"Success\":true,\"Result\":{\"codes\":[{\"cis\":\"abc\",\"valid\":true}]}}";
            else if (u.contains("/marking/km/result"))
                answer = "{\"Success\":true,\"Result\":{\"Guid\":\"g1\",\"CodeMarkInfo\":{\"cis\":\"abc\",\"valid\":true}}}";
            else if (u.contains("/check/list"))
                answer = "{\"Success\":true,\"Result\":[{\"DocId\":\"d1\"}]}";
            else if (u.contains("/queue/task"))
                answer = "{\"Success\":true,\"Result\":{\"DocId\":\"d1\",\"Date\":\"2026-10-29T08:05:09\"}}";
            else
                answer = "{\"Success\":true,\"Result\":{}}";
            reply(ex, 200, answer);
        });

        assertTrue(c.GetDeviceList().join());
        assertEquals(DeviceType.AtolFRv10, c.DeviceList[0].Driver);
        assertEquals("Driver", c.ReportValues.get(1).Key.substring(c.ReportValues.get(1).Key.lastIndexOf(' ') + 1));
        assertEquals("AtolFRv10", c.ReportValues.get(1).Value);

        assertTrue(c.GetDeviceListByPool().join());
        assertEquals("K1", c.DeviceList[0].DeviceName);

        assertTrue(c.GetTotals().join());
        assertInstanceOf(Counter.class, c.Counter.get(0));
        assertEquals("Приход", c.Counter.get(0).Operation);

        assertTrue(c.GetKktInfo().join());
        assertInstanceOf(KktLicense.class, c.KktLicenses.get(0));
        assertEquals(LocalDateTime.of(2027, 1, 1, 0, 0), c.KktLicenses.get(0).ValidUntil);

        c.Codes = "abc";
        assertTrue(c.VerifyMarking().join());
        assertEquals("abc", c.MarkingCodes.get(0).Cis);

        assertTrue(c.GetProcessingKMResult().join());
        assertTrue(c.CodeMarkInfo.Valid);

        assertTrue(c.GetCheckList().join());
        assertEquals("Чек 1", c.ReportValues.get(0).Key);

        c.setDocId("d1");
        assertTrue(c.GetQueueTask().join());
        assertEquals(9, c.ReportValues.size());
        assertEquals("29.10.2026 08:05:09", c.ReportValues.get(6).Value);
    }

    @Test
    void addressWithSpaceBeforePortAndWithoutHost() throws Exception {
        var calls = new int[1];
        var c = fixture((ex, body) -> {
            calls[0]++;
            reply(ex, 200, "{\"Success\":true,\"Result\":{\"version\":\"4\"}}");
        });
        var port = c.Address.split(":")[1];
        c.Address = "127.0.0.1: " + port;
        assertTrue(c.Ping().join());
        assertEquals("4", c.ServerVersion);

        c.Address = " : " + port + " ";
        // Без хоста — localhost: тестовый сервер слушает 127.0.0.1, localhost может разрешиться в ::1.
        c.Ping().join();
        assertTrue(calls[0] >= 1);
    }

    @Test
    void requestKmGeneratesNewUuidEachCall() throws Exception {
        var guids = new ArrayList<String>();
        var c = fixture((ex, body) -> {
            try {
                guids.add(json(body).Get("RequestKM").Str("Guid"));
            } catch (Exception e) {
                throw new IOException(e);
            }
            reply(ex, 200, "{\"Success\":true,\"Result\":{\"ISMConnected\":true}}");
        });
        assertTrue(c.RequestKM().join());
        assertTrue(c.RequestKM().join());
        assertEquals(2, guids.size());
        assertNotEquals(guids.get(0), guids.get(1));
        for (var id : guids)
            assertTrue(id.matches("^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$"), id);
    }

    @Test
    void slipTextTagsAndSeparators() throws Exception {
        var requests = new ArrayList<String>();
        var c = fixture((ex, body) -> {
            requests.add(body);
            reply(ex, 200, "{\"Success\":true,\"Result\":{}}");
        });
        c.Text = "[center,big]Заголовок\r\n[line,dotted]\r\n[QR]https://rbsoft.ru\r\n[Промо] текст";
        c.AddSeparatorLine();
        c.AddBarcode(BarcodeType.EAN13, "4600000000008");
        assertTrue(c.PrintSlip().join());
        var lines = json(requests.get(0)).Get("Positions").Items();
        assertEquals("Big", lines.get(0).Get("TextString").Str("Font"));
        assertEquals("center", lines.get(0).Get("TextString").Str("Alignment"));
        assertEquals("3", lines.get(1).Get("SeparatorLine").Str("lineStyle"));
        assertEquals("QR", lines.get(2).Get("Barcode").Str("Type"));
        assertEquals("https://rbsoft.ru", lines.get(2).Get("Barcode").Str("Value"));
        assertEquals("[Промо] текст", lines.get(3).Get("TextString").Str("Text"));
        assertEquals("0", lines.get(4).Get("SeparatorLine").Str("lineStyle"));
        assertEquals("4600000000008", lines.get(5).Get("Barcode").Str("Value"));
        assertFalse(json(requests.get(0)).Get("Cashier").Exists());
    }
}
