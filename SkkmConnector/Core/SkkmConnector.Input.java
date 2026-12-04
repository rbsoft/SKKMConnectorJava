package Core;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import Dto.Enums.*;
import Dto.Positions.*;
import Dto.Positions.Position.PositionTable;

abstract class SkkmConnectorInput extends SkkmConnectorOutput {
    /** Начало периода отбора. Не задано ({@link #DateTimeMinValue} или null) — параметр from в список не уходит. */
    public LocalDateTime FromDate = DateTimeMinValue;

    /** Конец периода отбора. Не задано ({@link #DateTimeMinValue} или null) — параметр to в список не уходит. */
    public LocalDateTime ToDate = DateTimeMinValue;

    // Наличные

    /**
     * Сумма внесения/выемки. Вход и выход: после CashIn, CashOut, GetCashIn, GetCashOut —
     * фактическая сумма операции из ответа (поле Sum), после GetOverall — наличные в денежном ящике.
     */
    public BigDecimal CashAmount = BigDecimal.ZERO;

    /** Текст нефискального документа. */
    public String Text = "";

    // Чек

    /** Тип чека / задания. Сохраняется между чеками: Clear и NewCheck его не сбрасывают. */
    public CheckType PaymentType = CheckType.Sale;

    /** Система налогообложения. Сохраняется между чеками: Clear и NewCheck его не сбрасывают. */
    public TaxSystem TaxVariant = TaxSystem.Osn;

    /** Часовая зона. */
    public CheckTimeZone TimeZone;

    /**
     * Чек только в электронном виде (без печати на бумаге).
     * true — не печатать; для обычной печати оставляйте false.
     */
    public boolean IsElectronically;

    /** Текст для печати перед товарной частью */
    public String TextBefore = "";

    /** Текст для печати после товарной части чека */
    public String TextAfter = "";

    /** Место проведения расчётов */
    public String SaleLocation = "";

    /** Адрес проведения расчётов */
    public String SaleAddress = "";

    /** Адрес электронной почты отправителя чека */
    public String SenderEmail = "";

    /** Признак применения ККТ при осуществлении расчета в безналичном порядке в сети «Интернет» */
    public boolean IsOperationOnline;

    /** Дополнительный реквизит чека (БСО), тег 1192 */
    public String AdditionalAttribute = "";

    // Отраслевой реквизит чека (тег 1261)

    /** Идентификатор ФОИВ отраслевого реквизита чека. */
    public String IndustryAttributeIdentifierFoiv = "";

    /** Дата документа-основания отраслевого реквизита чека. */
    public String IndustryAttributeDocumentDate = "";

    /** Номер документа-основания отраслевого реквизита чека. */
    public String IndustryAttributeDocumentNumber = "";

    /** Значение отраслевого реквизита чека. */
    public String IndustryAttributeAttributeValue = "";

    // Дополнительный реквизит пользователя (тег 1084)

    /** Наименование дополнительного реквизита пользователя. */
    public String UserAttributeName = "";

    /** Значение дополнительного реквизита пользователя. */
    public String UserAttributeValue = "";

    // Операционный реквизит чека (тег 1270)

    /** Дата и время операции операционного реквизита чека. */
    public String OperationalAttributeDateTime = "";

    /** Идентификатор операции операционного реквизита чека. */
    public Integer OperationalAttributeOperationID;

    /** Данные операции операционного реквизита чека. */
    public String OperationalAttributeOperationData = "";

    // Сведения о безналичной оплате, добавленные AddElectronicPaymentInfo.
    final List<ElectronicPaymentItem> _electronicPayments = new ArrayList<>();

    // Элемент _electronicPayments.
    record ElectronicPaymentItem(BigDecimal Amount, ElectronicPaymentMethod Method, String Identifiers, String Information) {
    }

    /**
     * Добавляет сведения о безналичной оплате в чек; для нескольких оплат вызывается несколько раз.
     *
     * @param amount Сумма безналичной оплаты по данной транзакции.
     * @param paymentMethod Признак способа безналичной оплаты. Если не указан — в запрос не входит.
     * @param identifiers Идентификаторы оплаты (например, RRN). Пустые в запрос не входят.
     * @param additionalInformation Дополнительные сведения об оплате. Пустые в запрос не входят.
     */
    public void AddElectronicPaymentInfo(BigDecimal amount, ElectronicPaymentMethod paymentMethod, String identifiers, String additionalInformation) {
        _electronicPayments.add(new ElectronicPaymentItem(amount, paymentMethod, identifiers, additionalInformation));
    }

    /** {@link #AddElectronicPaymentInfo(BigDecimal, ElectronicPaymentMethod, String, String)} без доп. сведений. */
    public void AddElectronicPaymentInfo(BigDecimal amount, ElectronicPaymentMethod paymentMethod, String identifiers) {
        AddElectronicPaymentInfo(amount, paymentMethod, identifiers, "");
    }

    /** {@link #AddElectronicPaymentInfo(BigDecimal, ElectronicPaymentMethod, String, String)} без идентификаторов и доп. сведений. */
    public void AddElectronicPaymentInfo(BigDecimal amount, ElectronicPaymentMethod paymentMethod) {
        AddElectronicPaymentInfo(amount, paymentMethod, "", "");
    }

    /** {@link #AddElectronicPaymentInfo(BigDecimal, ElectronicPaymentMethod, String, String)} только с суммой. */
    public void AddElectronicPaymentInfo(BigDecimal amount) {
        AddElectronicPaymentInfo(amount, null, "", "");
    }

    /** Признак агента */
    public AgentType AgentSign;

    /** Операция платёжного агента. */
    public String PayingAgentOperation = "";

    /** Телефон(ы) платёжного агента. */
    public String[] PayingAgentPhone;

    /** Телефон(ы) оператора по приёму платежей. */
    public String[] ReceivePaymentsOperatorPhone;

    /** Телефон(ы) оператора перевода. */
    public String[] MoneyTransferOperatorPhone;

    /** Наименование оператора перевода. */
    public String MoneyTransferOperatorName = "";

    /** Адрес оператора перевода. */
    public String MoneyTransferOperatorAddress = "";

    /** ИНН оператора перевода. */
    public String MoneyTransferOperatorVatin = "";

    /** Наименование поставщика. */
    public String VendorDataName = "";

    /** Телефон(ы) поставщика. */
    public String[] VendorDataPhones;

    /** ИНН поставщика. */
    public String VendorDataVatin = "";

    /** Наименование организации или фамилия, имя, отчество (при наличии) */
    public String CustomerInfo;

    /** ИНН покупателя */
    public String CustomerVatin;

    /** Электронная почта покупателя */
    public String CustomerEmail;

    /** Номер телефона покупателя */
    public String CustomerPhone;

    /** Дата рождения покупателя (клиента) в формате "DD.MM.YYYY" */
    public String CustomerDateOfBirth;

    /**
     * Числовой код страны, гражданином которой является покупатель (клиент).
     * Код страны указывается в соответствии с Общероссийским классификатором стран мира ОКСМ.
     */
    public String CustomerCitizenship;

    /** Числовой код вида документа, удостоверяющего личность (ФФД, Таблица 116) */
    public String CustomerDocumentTypeCode;

    /** Данные документа, удостоверяющего личность */
    public String CustomerDocumentData;

    /** Адрес покупателя (клиента) */
    public String CustomerAddress;

    /** Сумма наличной оплаты. */
    public BigDecimal Cash = BigDecimal.ZERO;

    /** Сумма безналичными средствами. */
    public BigDecimal ElectronicPayment = BigDecimal.ZERO;

    /** Сумма предоплатой (зачётом аванса). */
    public BigDecimal AdvancePayment = BigDecimal.ZERO;

    /** Сумма постоплатой (в кредит). */
    public BigDecimal Credit = BigDecimal.ZERO;

    /** Сумма встречным предоставлением. */
    public BigDecimal CashProvision = BigDecimal.ZERO;

    /**
     * Строки документа. Фискальную строку добавляет {@link #AddPosition},
     * текст — {@link #AddText}, картинку — {@link #AddPicture},
     * штрихкод — {@link #AddBarcode}, линию — {@link #AddSeparatorLine}.
     */
    public final PositionTable Positions = new PositionTable();

    /**
     * Добавление фискальной строки (товара, услуги) в чек.
     * Обязательны наименование, количество, цена со скидкой, сумма со скидкой, ставка НДС,
     * признак предмета расчёта и признак способа расчёта. Мера количества необязательна.
     *
     * @param name Наименование товара или услуги.
     * @param quantity Количество.
     * @param price Цена за единицу с учётом скидок и наценок.
     * @param sum Сумма позиции с учётом скидок и наценок.
     * @param tax Ставка НДС.
     * @param signCalculationObject Признак предмета расчёта.
     * @param signMethodCalculation Признак способа расчёта.
     * @param measureOfQuantity Мера количества предмета расчёта (ФФД 1.2).
     */
    public Position AddPosition(
        String name,
        BigDecimal quantity,
        BigDecimal price,
        BigDecimal sum,
        TaxRate tax,
        SignCalculationObject signCalculationObject,
        SignMethodCalculation signMethodCalculation,
        MeasureOfQuantity measureOfQuantity) {
        var row = Positions.Add();
        row.FiscalString = true;
        row.Name = name;
        row.Quantity = quantity;
        row.PriceWithDiscount = price;
        row.SumWithDiscount = sum;
        row.Tax = tax;
        row.SignCalculationObject = signCalculationObject;
        row.SignMethodCalculation = signMethodCalculation;
        row.MeasureOfQuantity = measureOfQuantity;
        return row;
    }

    /** {@link #AddPosition(String, BigDecimal, BigDecimal, BigDecimal, TaxRate, SignCalculationObject, SignMethodCalculation, MeasureOfQuantity)} без меры количества. */
    public Position AddPosition(
        String name,
        BigDecimal quantity,
        BigDecimal price,
        BigDecimal sum,
        TaxRate tax,
        SignCalculationObject signCalculationObject,
        SignMethodCalculation signMethodCalculation) {
        return AddPosition(name, quantity, price, sum, tax, signCalculationObject, signMethodCalculation, null);
    }

    /** Добавление текстовой строки в документ. */
    public Position AddText(
        String text,
        PrintFont font,
        PrintAlignment alignment) {
        var row = Positions.Add();
        row.Text = text;
        row.Font = font;
        row.Alignment = alignment;
        return row;
    }

    /** {@link #AddText(String, PrintFont, PrintAlignment)} с выравниванием по левому краю. */
    public Position AddText(String text, PrintFont font) {
        return AddText(text, font, PrintAlignment.Left);
    }

    /** {@link #AddText(String, PrintFont, PrintAlignment)} обычным шрифтом по левому краю. */
    public Position AddText(String text) {
        return AddText(text, PrintFont.Normal, PrintAlignment.Left);
    }

    /**
     * Добавление картинки в документ.
     *
     * @param value Картинка в Base64 (BMP или PNG).
     * @param alignment Выравнивание. Если не указано — по центру (2), как на Сервере ККМ.
     */
    public Position AddPicture(String value, PictureAlignment alignment) {
        var row = Positions.Add();
        row.PictureValue = value;
        row.PictureAlignment = alignment;
        return row;
    }

    /** {@link #AddPicture(String, PictureAlignment)} по центру. */
    public Position AddPicture(String value) {
        return AddPicture(value, PictureAlignment.Center);
    }

    /**
     * Добавление разделительной линии в документ.
     *
     * @param lineStyle Стиль линии. Если не указан — сплошная.
     */
    public Position AddSeparatorLine(LineStyle lineStyle) {
        var row = Positions.Add();
        row.lineStyle = lineStyle;
        return row;
    }

    /** {@link #AddSeparatorLine(LineStyle)} сплошной линией. */
    public Position AddSeparatorLine() {
        return AddSeparatorLine(LineStyle.Solid);
    }

    /**
     * Добавление штрихкода в документ. Значение — текстом или в Base64: Base64 коннектор определяет сам.
     *
     * @param type Тип штрихкода.
     * @param value Значение штрихкода.
     * @param alignment Выравнивание.
     */
    public Position AddBarcode(BarcodeType type, String value, PrintAlignment alignment) {
        var row = Positions.Add();
        row.BarcodeType = type;
        row.BarcodeValue = value;
        row.BarcodeAlignment = alignment;
        return row;
    }

    /** {@link #AddBarcode(BarcodeType, String, PrintAlignment)} по центру. */
    public Position AddBarcode(BarcodeType type, String value) {
        return AddBarcode(type, value, PrintAlignment.Center);
    }

    /** {@link #AddBarcode(BarcodeType, String, PrintAlignment)} с пустым значением, по центру. */
    public Position AddBarcode(BarcodeType type) {
        return AddBarcode(type, "", PrintAlignment.Center);
    }

    // Коррекция

    /** Тип коррекции. Не задан — не передаётся. */
    public CorrectionTypes CorrectionDataType;

    /** Описание коррекции. */
    public String CorrectionDataDescription = "";

    /** Дата совершения корректируемого расчёта. Не задана — не передаётся. */
    public LocalDateTime CorrectionDataDate;

    /** Номер предписания налогового органа (для типа коррекции «По предписанию»). */
    public String CorrectionDataNumber = "";

    // Суммы НДС по ставкам для чека коррекции ФФД 1.05. Не заданные (null) не передаются.

    /** Сумма расчёта без НДС (коррекция 1.05). */
    public BigDecimal SumTaxNone;

    /** Сумма НДС 0% (коррекция 1.05). */
    public BigDecimal SumTax0;

    /** Сумма НДС 5% (коррекция 1.05). */
    public BigDecimal SumTax5;

    /** Сумма НДС 7% (коррекция 1.05). */
    public BigDecimal SumTax7;

    /** Сумма НДС 10% (коррекция 1.05). */
    public BigDecimal SumTax10;

    /** Сумма НДС 18% (коррекция 1.05). */
    public BigDecimal SumTax18;

    /** Сумма НДС 20% (коррекция 1.05). */
    public BigDecimal SumTax20;

    /** Сумма НДС 22% (коррекция 1.05). */
    public BigDecimal SumTax22;

    /** Сумма НДС по расчётной ставке 10/110 (коррекция 1.05). */
    public BigDecimal SumTax110;

    /** Сумма НДС по расчётной ставке 18/118 (коррекция 1.05). */
    public BigDecimal SumTax118;

    /** Сумма НДС по расчётной ставке 20/120 (коррекция 1.05). */
    public BigDecimal SumTax120;

    /** Сумма НДС по расчётной ставке 22/122 (коррекция 1.05). */
    public BigDecimal SumTax122;

    /** Сумма НДС по расчётной ставке 5/105 (коррекция 1.05). */
    public BigDecimal SumTax105;

    /** Сумма НДС по расчётной ставке 7/107 (коррекция 1.05). */
    public BigDecimal SumTax107;

    // Маркировка (вход)

    /** Код маркировки в кодировке Base64 */
    public String MarkingCode = "";

    /** Планируемый статус товара. */
    public MarkingPlannedStatus PlannedStatus = MarkingPlannedStatus.Sold;

    /** Количество товара */
    public BigDecimal Quantity = BigDecimal.ONE;

    /** Мера количества предмета расчёта. */
    public MeasureOfQuantity MeasureOfQuantity = Dto.Enums.MeasureOfQuantity.Piece;

    /** Числитель дробного количества товара */
    public int FractionalQuantityNumerator;

    /** Знаменатель дробного количества товара. */
    public int FractionalQuantityDenominator;

    /** Не отправлять результат проверки на сервер ОИСМ. */
    public boolean NotSendToServer;

    /** Признак ожидания ответа ОИСМ. */
    public boolean WaitForResult;

    /** Уникальный код запроса КМ */
    public String Guid = "";

    /** Признак подтверждения кода маркировки. */
    public KmConfirmationType ConfirmationType = KmConfirmationType.Included;

    /**
     * Коды маркировки для проверки — одной строкой через запятую:
     * {@code Codes = "код1,код2"}.
     */
    public String Codes = "";

    /**
     * Коды из {@link #Codes} массивом: делим по запятой (и по переносу строки), пустые пропускаем.
     */
    String[] CodeList() {
        return Arrays.stream(Codes.split("[,\\n\\r]", -1)).map(String::strip).filter(code -> !code.isEmpty()).toArray(String[]::new);
    }

    // ── Подготовка входа ──

    /**
     * Очищает данные чека.
     * Тип чека, СНО, кассира, данные маркировки и прочие результаты прошлого вызова не сбрасывает.
     */
    public void Clear() {
        CustomerInfo = "";
        CustomerVatin = "";
        CustomerEmail = "";
        CustomerPhone = "";
        CustomerDateOfBirth = "";
        CustomerCitizenship = "";
        CustomerDocumentTypeCode = "";
        CustomerDocumentData = "";
        CustomerAddress = "";

        SenderEmail = "";
        SaleAddress = "";
        SaleLocation = "";
        TimeZone = null;

        UserAttributeName = "";
        UserAttributeValue = "";

        TextBefore = "";
        TextAfter = "";

        Positions.clear();
        Counter = List.of();
        _electronicPayments.clear();

        Cash = BigDecimal.ZERO;
        ElectronicPayment = BigDecimal.ZERO;
        Credit = BigDecimal.ZERO;
        AdvancePayment = BigDecimal.ZERO;
        CashProvision = BigDecimal.ZERO;

        CashAmount = BigDecimal.ZERO;

        CorrectionDataType = null;
        CorrectionDataDescription = "";
        CorrectionDataDate = null;
        CorrectionDataNumber = "";
        AdditionalAttribute = "";

        IsElectronically = false;
        IsOperationOnline = false;
        AgentSign = null;
        PayingAgentOperation = "";
        PayingAgentPhone = null;
        ReceivePaymentsOperatorPhone = null;
        MoneyTransferOperatorPhone = null;
        MoneyTransferOperatorName = "";
        MoneyTransferOperatorAddress = "";
        MoneyTransferOperatorVatin = "";
        VendorDataName = "";
        VendorDataPhones = null;
        VendorDataVatin = "";

        OperationalAttributeDateTime = "";
        OperationalAttributeOperationData = "";
        OperationalAttributeOperationID = null;

        IndustryAttributeAttributeValue = "";
        IndustryAttributeDocumentDate = "";
        IndustryAttributeDocumentNumber = "";
        IndustryAttributeIdentifierFoiv = "";

        ShiftNumber = 0;
        CheckNumber = 0;
        FromDate = DateTimeMinValue;
        ToDate = DateTimeMinValue;
        IsProcessed = null;
        FiscalDatetime = DateTimeMinValue;
        ErrorCode = 0;
        ErrorDescription = "";

        SumTax0 = SumTax5 = SumTax7 = SumTax10 = SumTax18 = SumTax20 = SumTax22 = SumTaxNone = null;
        SumTax105 = SumTax107 = SumTax110 = SumTax118 = SumTax120 = SumTax122 = null;
    }

    /**
     * Очищает предыдущий чек и задаёт тип операции, систему налогообложения и, если переданы, кассира.
     *
     * @param paymentType Тип операции.
     * @param taxVariant Система налогообложения.
     * @param cashierName ФИО кассира. Пустое — остаётся заданный ранее.
     * @param cashierVatin ИНН кассира. Пустой — остаётся заданный ранее.
     */
    public void NewCheck(CheckType paymentType, TaxSystem taxVariant, String cashierName, String cashierVatin) {
        Clear();
        PaymentType = paymentType;
        TaxVariant = taxVariant;
        if (cashierName.length() > 0)
            CashierName = cashierName;
        if (cashierVatin.length() > 0)
            CashierVatin = cashierVatin;
    }

    /** {@link #NewCheck(CheckType, TaxSystem, String, String)} без ИНН кассира. */
    public void NewCheck(CheckType paymentType, TaxSystem taxVariant, String cashierName) {
        NewCheck(paymentType, taxVariant, cashierName, "");
    }

    /** {@link #NewCheck(CheckType, TaxSystem, String, String)} без кассира. */
    public void NewCheck(CheckType paymentType, TaxSystem taxVariant) {
        NewCheck(paymentType, taxVariant, "", "");
    }

    // CashAmount — вход-выход: его тоже сбрасывает каждый ответ (см. SkkmConnectorOutput.ResetResponse).
    @Override
    void ResetResponse() {
        super.ResetResponse();
        CashAmount = BigDecimal.ZERO;
    }
}
