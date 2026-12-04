package rbsoftskkm.core;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;

// HTTP-вызов Сервера ККМ: JSON запроса, ответ сервера, разбор в свойства.
abstract class SkkmConnectorTransport extends SkkmConnectorResponse {
    private static final String ApiPath = "/PrintService/api/v4/";

    // Методы HTTP.
    static final String Get = "GET";
    static final String Post = "POST";

    final HttpClient _http = HttpClient.newBuilder()
        .version(HttpClient.Version.HTTP_1_1)
        .build();

    String DeviceQuery() {
        return "device=" + EscapeDataString(DeviceName);
    }

    String IdQuery() {
        return "id=" + EscapeDataString(getDocId());
    }

    /**
     * Запрос к серверу.
     */
    CompletableFuture<Boolean> Call(String method, String path) {
        return Call(method, path, null, null);
    }

    CompletableFuture<Boolean> Call(String method, String path, JsonObject body) {
        return Call(method, path, body, null);
    }

    /**
     * Запрос к серверу.
     */
    CompletableFuture<Boolean> Call(String method, String path, JsonObject body, Consumer<JsonElement> read) {
        var cts = new CompletableFuture<Void>();
        synchronized (_callLock) {
            _callCts = cts;
        }
        return Send(method, path, body, cts).handle((sent, error) -> {
            try {
                if (error != null)
                    throw error instanceof CompletionException && error.getCause() != null ? error.getCause() : error;
                // Каждый ответ отражает только сам себя.
                ResetResponse();
                _ok = sent.Ok();
                ErrorCode = sent.Code();
                ErrorDescription = sent.Description();
                var result = sent.Doc() != null ? sent.Doc().Get("Result") : JsonElement.Empty();
                ReportValues = ToReportValues(result);
                if (result.Exists() && read != null)
                    read.accept(result);
                // DocId теперь из ответа: в следующий чек коррекции 1.05 он сам не уйдёт.
                _docIdFromResponse = true;
                return _ok;
            } catch (RuntimeException e) {
                throw e;
            } catch (Throwable e) {
                throw new CompletionException(e);
            } finally {
                synchronized (_callLock) {
                    if (_callCts == cts)
                        _callCts = null;
                }
            }
        });
    }

    // Результат Send: успех, код, описание, разобранный ответ.
    record SendResult(boolean Ok, int Code, String Description, JsonElement Doc) {
    }

    private CompletableFuture<SendResult> Send(
        String method, String path, JsonObject body, CompletableFuture<Void> cancellation) {
        if (_disposed)
            return CompletableFuture.completedFuture(new SendResult(false, -1, "Коннектор закрыт. Создайте новый SkkmConnector.", null));

        var address = ParseAddress(Address);
        var host = address.Host();
        var port = address.Port();
        HttpRequest request;
        try {
            var builder = HttpRequest.newBuilder(new URI("http://" + host + ":" + port + ApiPath + path));
            builder.setHeader("api_key", Token);
            builder.setHeader("terminalId", TerminalId);
            if (body != null)
                builder.setHeader("Content-Type", "application/json; charset=utf-8");
            builder.method(method, body != null
                ? HttpRequest.BodyPublishers.ofString(ToJsonString(body), StandardCharsets.UTF_8)
                : HttpRequest.BodyPublishers.noBody());
            request = builder.build();
        } catch (Exception ex) {
            return CompletableFuture.completedFuture(new SendResult(false, -1, "Ошибка соединения: " + ex.getMessage(), null));
        }

        var response = _http.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        // Отмена: Cancel завершает cancellation, а он — сам HTTP-запрос.
        cancellation.whenComplete((v, e) -> response.cancel(true));
        return response.handle((answer, error) -> {
            if (cancellation.isCancelled())
                return new SendResult(false, -3, "Запрос отменён", null);
            if (error != null) {
                var cause = error instanceof CompletionException && error.getCause() != null ? error.getCause() : error;
                if (cause instanceof CancellationException)
                    return new SendResult(false, -3, "Запрос отменён", null);
                if (cause instanceof IOException)
                    return new SendResult(false, -1, "Ошибка соединения: " + cause.getMessage(), null);
                throw new CompletionException(cause);
            }
            var text = answer.body();
            var status = answer.statusCode();
            if (status != 200) {
                var description = ErrorText(text);
                return new SendResult(false, status, description != null ? description : HttpStatusError(host, port, status), null);
            }
            if (text == null || text.isBlank())
                return new SendResult(false, 0, "", null);

            try {
                var doc = JsonElement.Parse(text);
                if (doc.ValueKind == JsonValueKind.Object)
                    return new SendResult(doc.Bool("Success"), doc.Int("Code"), doc.Str("Description"), doc);
            } catch (JsonException e) {
            }
            return new SendResult(false, status, HttpStatusError(host, port, status) + " Некорректный ответ сервера.", null);
        });
    }

    /**
     * Текст ошибки из тела: JSON Description или фраза в кавычках из абзаца страницы ошибки.
     * Абзац — тег p без класса внутри div#content. p.heading1 — заголовок, его пропускаем.
     */
    private static String ErrorText(String body) {
        if (body == null || body.isBlank())
            return null;

        var trimmed = body.replaceFirst("^[\\uFEFF \\t\\r\\n]+", "");
        if (trimmed.startsWith("{")) {
            try {
                var doc = JsonElement.Parse(trimmed);
                var description = doc.ValueKind == JsonValueKind.Object
                    ? doc.Str("Description")
                    : "";
                return description.length() > 0 ? description : null;
            } catch (JsonException e) {
                return null;
            }
        }

        final String paragraph = "<p>";
        var lower = body.toLowerCase(java.util.Locale.ROOT);
        var from = lower.indexOf(paragraph);
        if (from < 0)
            return null;
        from += paragraph.length();
        var to = lower.indexOf("</p>", from);
        if (to < 0)
            return null;

        var text = HtmlDecode(body.substring(from, to));
        var quote = text.indexOf('"');
        if (quote >= 0) {
            var end = text.indexOf('"', quote + 1);
            if (end >= 0)
                text = text.substring(quote + 1, end);
        }
        text = text.strip();
        return text.length() > 0 ? text : null;
    }

    private static final Map<String, String> HtmlEntities = Map.of(
        "quot", "\"", "amp", "&", "lt", "<", "gt", ">", "apos", "'", "nbsp", " ", "laquo", "«", "raquo", "»");

    // Расшифровка HTML: именованные (&quot;) и числовые (&#34;, &#x22;) ссылки.
    private static String HtmlDecode(String text) {
        var sb = new StringBuilder();
        var i = 0;
        while (i < text.length()) {
            var ch = text.charAt(i);
            var semicolon = ch == '&' ? text.indexOf(';', i) : -1;
            if (semicolon > i + 1 && semicolon - i <= 10) {
                var entity = text.substring(i + 1, semicolon);
                String value = null;
                try {
                    if (entity.startsWith("#x") || entity.startsWith("#X"))
                        value = Character.toString(Integer.parseInt(entity.substring(2), 16));
                    else if (entity.startsWith("#"))
                        value = Character.toString(Integer.parseInt(entity.substring(1)));
                    else
                        value = HtmlEntities.get(entity);
                } catch (IllegalArgumentException e) {
                    value = null;
                }
                if (value != null) {
                    sb.append(value);
                    i = semicolon + 1;
                    continue;
                }
            }
            sb.append(ch);
            i++;
        }
        return sb.toString();
    }

    /** Текст ошибки HTTP */
    private static String HttpStatusError(String host, int port, int status) {
        var text = host + ":" + port + " Код ошибки: " + status + ".";
        if (status == 401)
            text += " Авторизация не пройдена.";
        else if (status == 404)
            text += " Ресурс не найден на сервере.";
        else if (status == 500)
            text += " Сбой на сервере.";
        return text;
    }

    // Хост и порт.
    record HostPort(String Host, int Port) {
    }

    /**
     * Разбирает {@link #Address} на хост и порт (по умолчанию 4398).
     */
    private static HostPort ParseAddress(String address) {
        final int defaultPort = 4398;
        var value = address.strip();
        if (value.length() == 0)
            return new HostPort("localhost", defaultPort);

        var separator = value.lastIndexOf(':');
        if (separator < 0)
            return new HostPort(value, defaultPort);
        var port = TryParseInt(value.substring(separator + 1));
        if (port == null || port < 1 || port > 65535)
            return new HostPort(value, defaultPort);

        // ":4398" — порт без хоста.
        var host = separator == 0 ? "localhost" : value.substring(0, separator);
        return new HostPort(host, port);
    }

    /**
     * Постановка задания в очередь (POST .../async): в ответе — docId.
     */
    CompletableFuture<Boolean> PostTask(String path, JsonObject body) {
        return Call(Post, path, body, r -> {
            if (_ok)
                setDocId(r.Text());
        });
    }

    /**
     * GET документа по идентификатору (docId): чек, отчёт, внесение, слип и т. д.
     */
    CompletableFuture<Boolean> GetDocument(String path) {
        return GetDocument(path, null);
    }

    CompletableFuture<Boolean> GetDocument(String path, Consumer<JsonElement> read) {
        return Call(Get, path + "?" + IdQuery(), null, read != null ? read : this::ReadDocument);
    }

    /**
     * GET списка. device всегда; from, to, shift и isProcessed — только если заданы.
     */
    CompletableFuture<Boolean> GetReportList(String path) {
        return GetReportList(path, null);
    }

    CompletableFuture<Boolean> GetReportList(String path, Consumer<JsonElement> read) {
        var query = DeviceQuery();
        if (FromDate != null && !FromDate.equals(DateTimeMinValue))
            query += "&from=" + FromDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        if (ToDate != null && !ToDate.equals(DateTimeMinValue))
            query += "&to=" + ToDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        if (ShiftNumber > 0)
            query += "&shift=" + ShiftNumber;
        if (IsProcessed != null && IsProcessed)
            query += "&isProcessed=true";
        if (IsProcessed != null && !IsProcessed)
            query += "&isProcessed=false";
        return Call(Get, path + "?" + query, null, read);
    }

    // Экранирование для адреса: всё, кроме A-Z a-z 0-9 - _ . ~, кодируется %XX (UTF-8).
    static String EscapeDataString(String value) {
        var sb = new StringBuilder();
        for (var b : value.getBytes(StandardCharsets.UTF_8)) {
            var ch = (char) (b & 0xFF);
            if ((ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9') || "-_.~".indexOf(ch) >= 0)
                sb.append(ch);
            else
                sb.append('%').append(String.format("%02X", b & 0xFF));
        }
        return sb.toString();
    }

    // JSON запроса: с отступами, кириллица без \\u-экранирования.
    static String ToJsonString(Object node) {
        var sb = new StringBuilder();
        WriteJson(sb, node, 0);
        return sb.toString();
    }

    private static void WriteJson(StringBuilder sb, Object node, int indent) {
        if (node == null) {
            sb.append("null");
        } else if (node instanceof Map<?, ?> map) {
            if (map.isEmpty()) {
                sb.append("{}");
                return;
            }
            sb.append('{');
            var first = true;
            for (var entry : map.entrySet()) {
                sb.append(first ? "\n" : ",\n");
                first = false;
                sb.append("  ".repeat(indent + 1));
                WriteString(sb, (String) entry.getKey());
                sb.append(": ");
                WriteJson(sb, entry.getValue(), indent + 1);
            }
            sb.append('\n').append("  ".repeat(indent)).append('}');
        } else if (node instanceof List<?> list) {
            if (list.isEmpty()) {
                sb.append("[]");
                return;
            }
            sb.append('[');
            var first = true;
            for (var item : list) {
                sb.append(first ? "\n" : ",\n");
                first = false;
                sb.append("  ".repeat(indent + 1));
                WriteJson(sb, item, indent + 1);
            }
            sb.append('\n').append("  ".repeat(indent)).append(']');
        } else if (node instanceof String text) {
            WriteString(sb, text);
        } else if (node instanceof BigDecimal number) {
            sb.append(number.toPlainString());
        } else if (node instanceof Boolean || node instanceof Integer || node instanceof Long) {
            sb.append(node);
        } else {
            throw new IllegalArgumentException("Тип не поддерживается: " + node.getClass().getName());
        }
    }

    private static void WriteString(StringBuilder sb, String text) {
        sb.append('"');
        for (var i = 0; i < text.length(); i++) {
            var ch = text.charAt(i);
            switch (ch) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                default -> {
                    if (ch < 0x20)
                        sb.append(String.format("\\u%04X", (int) ch));
                    else
                        sb.append(ch);
                }
            }
        }
        sb.append('"');
    }
}
