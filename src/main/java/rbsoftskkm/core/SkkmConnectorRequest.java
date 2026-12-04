package rbsoftskkm.core;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.ToIntFunction;
import rbsoftskkm.dto.enums.*;
import rbsoftskkm.dto.positions.*;

// Входные свойства
abstract class SkkmConnectorRequest extends SkkmConnectorInput {
    /**
     * Касса и кассир — основа запроса документа (смена, отчёты, денежный ящик). Кассир уходит всегда, даже пустой.
     */
    JsonObject CheckBase() {
        return Obj(
            F("DeviceName", DeviceName),
            F("Cashier", Obj(F("Name", CashierName.trim()), F("Vatin", CashierVatin.trim()))));
    }

    /**
     * Чек (POST check) и чек коррекции ФФД 1.2 (POST correction120). Данные коррекции — если заполнены.
     */
    JsonObject CheckBody() {
        var positions = new JsonArray();
        for (var row : Positions)
            positions.addAll(PositionJson(row));
        return Add(CheckBase(),
            F("PaymentType", PaymentType.getValue()),
            F("TaxVariant", TaxVariant.getValue()),
            F("CorrectionData", CorrectionJson()),
            F("Customer", CustomerJson()),
            F("SaleLocation", SaleLocation),
            F("SaleAddress", SaleAddress),
            F("SenderEmail", SenderEmail),
            F("OperationOnline", IsOperationOnline),
            F("IndustryAttribute", Group(
                F("IdentifierFoiv", IndustryAttributeIdentifierFoiv), F("DocumentDate", IndustryAttributeDocumentDate),
                F("DocumentNumber", IndustryAttributeDocumentNumber),
                F("AttributeValue", NullIfEmpty(IndustryAttributeAttributeValue)))),
            F("UserAttribute", Group(F("Name", UserAttributeName), F("Value", UserAttributeValue))),
            F("OperationalAttribute", Group(
                F("DateTime", OperationalAttributeDateTime), F("OperationId", OperationalAttributeOperationID),
                F("OperationData", OperationalAttributeOperationData))),
            F("ElectronicPaymentInfo", ElectronicPaymentInfo()),
            F("Electronically", IsElectronically),
            F("TimeZone", Int(TimeZone, CheckTimeZone::getValue)),
            F("TextBefore", TextBefore),
            F("TextAfter", TextAfter),
            // Пустой дополнительный реквизит (тег 1192) не передаётся.
            F("AdditionalAttribute", NullIfEmpty(AdditionalAttribute)),
            F("AgentSign", Int(AgentSign, AgentType::getValue)),
            F("AgentData", Group(
                F("PayingAgentOperation", PayingAgentOperation),
                F("PayingAgentPhone", EmptyArrayAsNull(PayingAgentPhone)),
                F("ReceivePaymentsOperatorPhone", EmptyArrayAsNull(ReceivePaymentsOperatorPhone)),
                F("MoneyTransferOperatorPhone", EmptyArrayAsNull(MoneyTransferOperatorPhone)),
                F("MoneyTransferOperatorName", MoneyTransferOperatorName),
                F("MoneyTransferOperatorAddress", NullIfEmpty(MoneyTransferOperatorAddress)),
                F("MoneyTransferOperatorVatin", MoneyTransferOperatorVatin))),
            F("Vendor", Group(F("Name", VendorDataName), F("Phones", VendorDataPhones), F("Vatin", VendorDataVatin))),
            F("Payments", PaymentsJson()),
            F("Positions", positions));
    }

    /**
     * Чек коррекции ФФД 1.05 (POST correction105): суммы по ставкам вместо позиций.
     */
    JsonObject Correction105Body() {
        return Add(CheckBase(),
            F("DocId", ExplicitDocId()),
            F("PaymentType", PaymentType.getValue()),
            F("TaxVariant", TaxVariant.getValue()),
            F("Customer", CustomerJson()),
            F("AdditionalAttribute", NullIfEmpty(AdditionalAttribute)),
            F("CorrectionData", CorrectionJson()),
            F("Payments", PaymentsJson()),
            // Как в 1С: незаданные SumTax… в JSON не входят.
            F("SumTaxNone", SumTaxNone), F("SumTax0", SumTax0), F("SumTax5", SumTax5), F("SumTax7", SumTax7),
            F("SumTax10", SumTax10), F("SumTax18", SumTax18), F("SumTax20", SumTax20), F("SumTax22", SumTax22),
            F("SumTax105", SumTax105), F("SumTax107", SumTax107), F("SumTax110", SumTax110),
            F("SumTax118", SumTax118), F("SumTax120", SumTax120), F("SumTax122", SumTax122));
    }

    /**
     * Слип (POST slip): сначала многострочный Text, затем нефискальные строки Positions. Кассир не передаётся.
     */
    JsonObject SlipBody() {
        var lines = new JsonArray();
        if (Text.length() > 0)
            for (var line : Text.replace("\r\n", "\n").split("\n", -1))
                lines.add(TextLine(line, null, null));
        for (var row : Positions)
            if (!row.FiscalString)
                lines.add(LineJson(row));
        return Obj(F("DeviceName", DeviceName), F("Positions", lines));
    }

    /**
     * Внесение / выемка (POST cashin, cashout).
     */
    JsonObject CashBody() {
        return Add(CheckBase(), F("Sum", CashAmount));
    }

    /**
     * Покупатель (Customer) — в чеке и в чеке коррекции 1.05; null, если ни одно поле не заполнено.
     */
    JsonObject CustomerJson() {
        return Group(
            F("Info", CustomerInfo), F("Vatin", CustomerVatin), F("Email", CustomerEmail), F("Phone", CustomerPhone),
            F("DateOfBirth", CustomerDateOfBirth), F("Citizenship", CustomerCitizenship),
            F("DocumentTypeCode", CustomerDocumentTypeCode), F("DocumentData", CustomerDocumentData), F("Address", CustomerAddress));
    }

    /**
     * Данные коррекции; null, если ни одно поле не заполнено.
     */
    JsonObject CorrectionJson() {
        return Group(
            F("Type", Int(CorrectionDataType, CorrectionTypes::getValue)),
            F("Description", CorrectionDataDescription),
            F("Date", CorrectionDataDate),
            F("Number", CorrectionDataNumber));
    }

    /**
     * Оплаты — всегда все пять сумм, в том числе нули.
     */
    JsonObject PaymentsJson() {
        return Obj(
            F("Cash", Cash), F("ElectronicPayment", ElectronicPayment), F("AdvancePayment", AdvancePayment),
            F("Credit", Credit), F("CashProvision", CashProvision));
    }

    /**
     * Тело RequestKM. Необязательные поля уходят вместе с обязательными, в том числе false и 0.
     */
    JsonObject RequestKmBody() {
        return Obj(
            F("DeviceName", DeviceName),
            F("RequestKM", Obj(
                F("Guid", Guid),
                F("NotSendToServer", NotSendToServer),
                F("WaitForResult", WaitForResult),
                F("MarkingCode", MarkingCode),
                F("PlannedStatus", PlannedStatus.getValue()),
                F("Quantity", Quantity),
                F("MeasureOfQuantity", MeasureOfQuantity.getValue()),
                F("FractionalQuantityNumerator", FractionalQuantityNumerator),
                F("FractionalQuantityDenominator", FractionalQuantityDenominator))));
    }

    /**
     * Сведения о безналичной оплате (ElectronicPaymentInfo) из AddElectronicPaymentInfo; null, если их нет.
     * Обязательна только сумма. Способ оплаты, идентификаторы и доп. сведения без значения в запрос не входят:
     * у способа оплаты 0 — это предоплата 100%, а не «не задано».
     */
    JsonArray ElectronicPaymentInfo() {
        if (_electronicPayments.size() == 0)
            return null;
        var list = new JsonArray();
        for (var p : _electronicPayments)
            list.add(Obj(
                F("Amount", p.Amount()),
                F("PaymentMethod", Int(p.Method(), ElectronicPaymentMethod::getValue)),
                F("Identifiers", NullIfEmpty(p.Identifiers())),
                F("AdditionalInformation", NullIfEmpty(p.Information()))));
        return list;
    }

    /**
     * Строка чека; текст фискальной строки печатается отдельной строкой после неё.
     */
    private static List<Object> PositionJson(Position row) {
        var lines = new ArrayList<Object>();
        lines.add(LineJson(row));
        if (row.FiscalString && !IsNullOrEmpty(row.Text))
            lines.add(TextLine(row.Text, row.TextFont, row.TextAlignment));
        return lines;
    }

    /**
     * Одна строка документа — по заполненным колонкам: товар, картинка, штрихкод, линия или текст.
     */
    private static JsonObject LineJson(Position row) {
        if (row.FiscalString)
            return Obj(F("FiscalString", FiscalString(row)));
        if (!IsNullOrEmpty(row.PictureValue))
            return Obj(F("Picture", Obj(F("Value", row.PictureValue), F("Alignment", row.PictureAlignment.getValue()))));
        if (!IsNullOrEmpty(row.BarcodeValue))
            return Barcode(row.BarcodeType, row.BarcodeValue, row.BarcodeAlignment);
        if (row.lineStyle != null)
            return Obj(F("SeparatorLine", Obj(F("lineStyle", row.lineStyle.getValue()))));
        return TextLine(row.Text != null ? row.Text : "", row.Font, row.Alignment);
    }

    /**
     * Товар или услуга (FiscalString). Плоские колонки Position собираются во вложенные блоки сервера.
     */
    private static JsonObject FiscalString(Position row) {
        return Obj(
            F("Name", row.Name),
            F("Quantity", row.Quantity),
            F("PriceWithDiscount", row.PriceWithDiscount),
            F("SumWithDiscount", row.SumWithDiscount),
            F("DiscountSum", row.DiscountSum),
            F("Tax", row.Tax),
            F("TaxSum", row.TaxSum),
            F("Department", row.Department),
            F("SignMethodCalculation", Int(row.SignMethodCalculation, SignMethodCalculation::getValue)),
            F("SignCalculationObject", Int(row.SignCalculationObject, SignCalculationObject::getValue)),
            // Не задана — штуки (0), тег в строке есть.
            F("MeasureOfQuantity", (row.MeasureOfQuantity != null ? row.MeasureOfQuantity : rbsoftskkm.dto.enums.MeasureOfQuantity.Piece).getValue()),
            // Без единицы измерения — «шт».
            F("MeasurementUnit", IsNullOrEmpty(row.MeasurementUnit) ? "шт" : row.MeasurementUnit),
            F("ExciseAmount", row.ExciseAmount),
            F("CountryOfOrigin", row.CountryOfOrigin),
            F("CustomsDeclaration", row.CustomsDeclaration),
            F("SignSubjectCalculationAgent", Int(row.SignSubjectCalculationAgent, AgentType::getValue)),
            // Блоки агента, поставщика и отраслевого реквизита — только при заполненном главном поле.
            F("AgentData", IsNullOrEmpty(row.PayingAgentOperation) ? null : Obj(
                F("PayingAgentOperation", row.PayingAgentOperation),
                F("PayingAgentPhone", EmptyArrayAsNull(row.PayingAgentPhone)),
                F("ReceivePaymentsOperatorPhone", EmptyArrayAsNull(row.ReceivePaymentsOperatorPhone)),
                F("MoneyTransferOperatorPhone", EmptyArrayAsNull(row.MoneyTransferOperatorPhone)),
                F("MoneyTransferOperatorName", NullIfEmpty(row.MoneyTransferOperatorName)),
                F("MoneyTransferOperatorAddress", NullIfEmpty(row.MoneyTransferOperatorAddress)),
                F("MoneyTransferOperatorVatin", NullIfEmpty(row.MoneyTransferOperatorVATIN)))),
            F("Vendor", IsNullOrEmpty(row.VendorDataName) ? null : Obj(
                F("Name", row.VendorDataName), F("Phones", row.VendorDataPhones), F("Vatin", row.VendorDataVatin))),
            // Дробное количество сервер применяет, только когда заданы обе части.
            F("FractionalQuantity", row.FractionalQuantityNumerator > 0 && row.FractionalQuantityDenominator > 0
                ? Obj(F("Numerator", row.FractionalQuantityNumerator), F("Denominator", row.FractionalQuantityDenominator)) : null),
            // Данные кода товара: Cis — в Barcode как есть, Cis_Base64 — в MarkingCode.
            F("GoodCodeData", Group(
                F("GTIN", NullIfEmpty(row.GTIN)), F("SerialNumber", NullIfEmpty(row.SerialNumber)),
                F("CommodityGroup", NullIfEmpty(row.CommodityGroup)), F("Barcode", NullIfEmpty(row.Cis)),
                F("MarkingCode", NullIfEmpty(row.Cis_Base64)), F("StampType", NullIfEmpty(row.StampType)))),
            F("IndustryAttribute", IsNullOrEmpty(row.IndustryAttributeIdentifierFoiv) ? null : Obj(
                F("IdentifierFoiv", row.IndustryAttributeIdentifierFoiv),
                F("DocumentDate", NullIfEmpty(row.IndustryAttributeDocumentDate)),
                F("DocumentNumber", NullIfEmpty(row.IndustryAttributeDocumentNumber)),
                F("AttributeValue", NullIfEmpty(row.IndustryAttributeAttributeValue)))),
            F("AdditionalAttribute", NullIfEmpty(row.AdditionalAttribute)));
    }

    /**
     * Штрихкод. Значение в Base64 уходит в ValueBase64, иначе в Value.
     */
    private static JsonObject Barcode(BarcodeType type, String value, PrintAlignment alignment) {
        return Obj(F("Barcode", Obj(
            F("Type", type.toString()), F(IsBase64(value) ? "ValueBase64" : "Value", value),
            F("Alignment", alignment != null ? alignment.toString().toLowerCase(java.util.Locale.ROOT) : null))));
    }

    /**
     * Строка в Base64: есть латинская буква и строка декодируется.
     */
    private static boolean IsBase64(String value) {
        var hasLatinLetter = value.chars().anyMatch(ch -> (ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z'));
        return hasLatinLetter && TryFromBase64String(value);
    }

    // Base64: пробелы и переносы пропускаются, длина кратна 4, «=» только в конце.
    private static boolean TryFromBase64String(String value) {
        var text = value.replaceAll("[ \\t\\r\\n]", "");
        if (text.length() % 4 != 0)
            return false;
        try {
            Base64.getDecoder().decode(text);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Строка текста с разметкой в начале: [center], [big], [QR], [line], [line,dotted], [dotted] —
     * уходит как текст, штрихкод или разделительная линия. Текст вида "[Промо]" без известных тегов печатается как есть.
     */
    private static JsonObject TextLine(String line, PrintFont font, PrintAlignment alignment) {
        BarcodeType barcodeType = null;
        LineStyle lineStyle = null;
        var hasLineTag = false;

        var close = line.startsWith("[") ? line.indexOf(']') : -1;
        if (close > 0) {
            var tags = Arrays.stream(line.substring(1, close).split(",", -1)).map(String::strip).filter(tag -> !tag.isEmpty()).toArray(String[]::new);
            hasLineTag = Arrays.stream(tags).anyMatch(tag -> tag.equalsIgnoreCase("line"));
            var recognized = hasLineTag;
            // Теги-числа пропускаем: тег [1] не должен стать шрифтом или стилем линии.
            for (var tag : tags) {
                if (Character.isDigit(tag.charAt(0)))
                    continue;
                // [bold] — шрифт; линия жирная, только вместе с [line].
                LineStyle style;
                BarcodeType barcode;
                PrintAlignment parsedAlignment;
                PrintFont parsedFont;
                if ((style = TryParse(LineStyle.class, tag)) != null && (style != LineStyle.Bold || hasLineTag))
                    lineStyle = style;
                else if ((barcode = TryParse(BarcodeType.class, tag)) != null)
                    barcodeType = barcode;
                else if ((parsedAlignment = TryParse(PrintAlignment.class, tag)) != null)
                    alignment = parsedAlignment;
                else if ((parsedFont = TryParse(PrintFont.class, tag)) != null)
                    font = parsedFont;
                else
                    continue;
                recognized = true;
            }
            if (recognized)
                line = line.substring(close + 1);
        }

        if (hasLineTag || (lineStyle != null && line.length() == 0))
            return Obj(F("SeparatorLine", Obj(F("lineStyle", (lineStyle != null ? lineStyle : LineStyle.Solid).getValue()))));
        if (barcodeType != null)
            return Barcode(barcodeType, line.strip(), alignment);
        return Obj(F("TextString", Obj(
            F("Text", line), F("Font", font != null ? font.toString() : null),
            F("Alignment", alignment != null ? alignment.toString().toLowerCase(java.util.Locale.ROOT) : null))));
    }

    // Элемент перечисления по имени без учёта регистра.
    private static <T extends Enum<T>> T TryParse(Class<T> type, String text) {
        for (T item : type.getEnumConstants())
            if (item.name().equalsIgnoreCase(text))
                return item;
        return null;
    }

    private static String NullIfEmpty(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    /** Пустой массив телефона не передаётся. */
    private static String[] EmptyArrayAsNull(String[] values) {
        return values != null && values.length > 0 ? values : null;
    }

    // null или пустая строка.
    private static boolean IsNullOrEmpty(String value) {
        return value == null || value.isEmpty();
    }

    // Число элемента перечисления или null.
    private static <T> Integer Int(T value, ToIntFunction<T> number) {
        return value != null ? number.applyAsInt(value) : null;
    }

    // Пара «имя — значение».
    record Field(String Name, Object Value) {
    }

    static Field F(String name, Object value) {
        return new Field(name, value);
    }

    /**
     * JSON-объект из пар «имя — значение»; null пропускается.
     */
    static JsonObject Obj(Field... fields) {
        return Add(new JsonObject(), fields);
    }

    static JsonObject Add(JsonObject target, Field... fields) {
        for (var field : fields)
            if (field.Value() != null)
                target.put(field.Name(), ToNode(field.Value()));
        return target;
    }

    // Значение — в узел JSON.
    private static Object ToNode(Object value) {
        if (value instanceof JsonObject || value instanceof JsonArray)
            return value;
        if (value instanceof String || value instanceof Boolean || value instanceof Integer || value instanceof Long)
            return value;
        if (value instanceof BigDecimal number)
            return number;
        if (value instanceof LocalDateTime date)
            return DateText(date);
        if (value instanceof TaxRate rate)
            return new TaxRateJsonConverter().Write(rate);
        if (value instanceof String[] items) {
            var array = new JsonArray();
            array.addAll(Arrays.asList(items));
            return array;
        }
        throw new IllegalArgumentException("Тип не поддерживается: " + value.getClass().getName());
    }

    // Дата в JSON: 2026-10-11T15:30:00, дробная часть — без хвостовых нулей.
    static String DateText(LocalDateTime date) {
        var text = String.format(java.util.Locale.ROOT, "%04d-%02d-%02dT%02d:%02d:%02d",
            date.getYear(), date.getMonthValue(), date.getDayOfMonth(), date.getHour(), date.getMinute(), date.getSecond());
        var ticks = date.getNano() / 100;
        if (ticks == 0)
            return text;
        var fraction = String.format(java.util.Locale.ROOT, "%07d", ticks).replaceAll("0+$", "");
        return text + "." + fraction;
    }

    /**
     * Блок запроса. Нет ни одного заполненного поля — null, блок не уходит.
     * Если блок есть, пустые строки внутри него остаются: это пустое значение, а не пропущенное поле.
     */
    static JsonObject Group(Field... fields) {
        for (var field : fields)
            if (!IsEmpty(field.Value()))
                return Obj(fields);
        return null;
    }

    /** Не заполнено: null, пустая строка, сумма 0 или пустой массив. */
    private static boolean IsEmpty(Object value) {
        if (value == null)
            return true;
        if (value instanceof String text)
            return text.equals("");
        if (value instanceof BigDecimal number)
            return number.signum() == 0;
        if (value instanceof Object[] array)
            return array.length == 0;
        return false;
    }

    /** JSON-объект запроса: поля в порядке добавления. */
    static final class JsonObject extends LinkedHashMap<String, Object> {
    }

    /** JSON-массив запроса. */
    static final class JsonArray extends ArrayList<Object> {
    }
}
