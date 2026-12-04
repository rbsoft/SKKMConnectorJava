package rbsoftskkm.core;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.IntFunction;
import java.util.regex.Pattern;
import rbsoftskkm.dto.enums.*;
import rbsoftskkm.dto.results.*;

abstract class SkkmConnectorResponse extends SkkmConnectorRequest {
    /**
     * Данные ККТ: Device (GetKktInfo), DeviceInfo / deviceInfo (документы, смены, чеки).
     */
    void ReadDevice(JsonElement d) {
        if (!d.Exists())
            return;
        DeviceModel = d.Str("Model");
        DeviceSerialNumber = d.Str("SerialNumber");
        DeviceFirmwareVersion = d.Str("FirmwareVersion");
        DeviceConfigurationVersion = d.Str("ConfigurationVersion");
        DeviceFfdVersion = d.Str("FfdVersion");
        DeviceFnFfdVersion = d.Str("FnFfdVersion");
        DeviceClass = d.Enum("DeviceClass", rbsoftskkm.dto.enums.DeviceClass::fromValue);
        DeviceTimeZone = d.Enum("TimeZone", CheckTimeZone::fromValue);
        DeviceIsFiscal = d.Bool("IsFiscal");
        KktLicenses = d.Get("KktLicenses").Items().stream().map(l -> {
            var license = new KktLicense();
            license.Number = l.Int("Number");
            license.Name = l.Str("Name");
            license.ValidFrom = l.Date("ValidFrom");
            license.ValidUntil = l.Date("ValidUntil");
            license.UnitVersion = l.Str("UnitVersion");
            license.Description = l.Str("Description");
            license.IsActive = l.Bool("IsActive");
            return license;
        }).toList();

        // Ширину строки в GetKktInfo присылает и статус ККТ — нулём из устройства не затираем.
        DeviceLineLength = d.IntOr("LineLength", DeviceLineLength);
        DeviceLineLengthPixels = d.IntOr("LineLengthPixels", DeviceLineLengthPixels);
    }

    /**
     * Статус ККТ: ответ GetStatus и блок Status в GetKktInfo.
     */
    void ReadStatus(JsonElement s) {
        ShiftNumber = s.Int("ShiftNumber");
        CheckNumber = s.Int("DocNumber");
        CheckNumberInShift = s.Int("DocNumberInShift");
        IsShiftOpened = s.Bool("IsShiftOpened");
        IsShiftExpired = s.Bool("IsShiftExpired");
        if (IsShiftExpired)
            ShiftState = rbsoftskkm.dto.enums.ShiftState.Expired;
        else if (IsShiftOpened)
            ShiftState = rbsoftskkm.dto.enums.ShiftState.Opened;
        else
            ShiftState = rbsoftskkm.dto.enums.ShiftState.Closed;
        CashBalance = s.Dec("CashSum");
        TotalSum = s.Dec("TotalSum");
        OpenShiftDate = s.DateOrNull("OpenShiftTime");
        ServerTime = s.Date("ComputerTime");
        DeviceTime = s.Date("DeviceTime");
        DeviceLineLength = s.Int("LineLength");
        DeviceLineLengthPixels = s.Int("LineLengthPixels");
        DeviceIsFiscal = s.Bool("IsFiscal");
        IsFnPresent = s.Bool("IsFnPresent");
        IsFnError = s.Bool("IsFnError");
        IsIsmDisconnected = s.Bool("IsIsmDisconnected");
        IsOfdDisconnected = s.Bool("IsOfdDisconnected");
        IsDrawerOpened = s.Bool("IsDrawerOpened");
        IsCheckPaperPresent = s.Bool("IsCheckPaperPresent");
        IsControlPaperPresent = s.Bool("IsControlPaperPresent");
        ErrorCodeDescription = s.Str("ErrorCodeDescription");
        if (s.Get("ErrorCode").Exists())
            ErrorCode = s.Int("ErrorCode");
        LicenseStatus = s.Enum("LicenseStatus", rbsoftskkm.dto.enums.LicenseStatus::fromValue);
        ReadWarnings(s.Get("Warnings"));
        ReadBacklog(s.Get("Backlog"));
    }

    /**
     * Предупреждения ФН: блок Warnings (статус, документ) или FnWarnings (результат операции).
     */
    void ReadWarnings(JsonElement w) {
        if (!w.Exists())
            return;
        FnWarningsIsCriticalError = w.Bool("CriticalError");
        FnWarningsIsMemoryOverflow = w.Bool("MemoryOverflow");
        FnWarningsIsNeedReplacement = w.Bool("NeedReplacement");
        FnWarningsIsOfdTimeout = w.Bool("OfdTimeout");
        FnWarningsIsResourceExhausted = w.Bool("ResourceExhausted");
    }

    /**
     * Очередь непереданных в ОФД документов.
     */
    void ReadBacklog(JsonElement b) {
        if (!b.Exists())
            return;
        BacklogDocumentsCounter = b.Long("DocumentsCounter");
        BacklogDocumentFirstNumber = b.Long("DocumentFirstNumber");
        BacklogDocumentFirstDateTime = b.Date("DocumentFirstDateTime");
    }

    /**
     * GetKktInfo: версия сервера, статус, ККТ, ФН, драйвер.
     */
    void ReadKktInfo(JsonElement r) {
        ServerVersion = r.Str("ServerVersion");
        if (r.Get("Status").Exists())
            ReadStatus(r.Get("Status"));
        ReadDevice(r.Get("Device"));

        var fn = r.Get("Fn");
        FnSerialNumber = fn.Str("SerialNumber");
        RnNumber = fn.Str("RnNumber");
        FnFnsUrl = fn.Str("FnsUrl");
        var validityDate = fn.Date("ValidityDate");
        if (!validityDate.equals(DateTimeMinValue))
            FnValidityDate = validityDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        OrganizationInfo = fn.Str("OrganizationName");
        FnVatin = fn.Str("Vatin");
        FnOfdName = fn.Get("Ofd").Str("Name");
        FnOfdVatin = fn.Get("Ofd").Str("Vatin");
        FnSaleAddress = fn.Str("SaleAddress");
        FnSaleLocation = fn.Str("SaleLocation");

        var driver = r.Get("Driver");
        DriverType = driver.Str("Type");
        DriverVersion = driver.Str("Version");
        DriverVendor = driver.Str("Vendor");
    }

    /**
     * Выходные параметры смены и отчёта: outputParameters (результат операции), OutputParameters (документ).
     * Номера, которых в блоке нет (0), не затирают уже прочитанные.
     */
    void ReadOutputParameters(JsonElement o) {
        if (!o.Exists())
            return;
        var shiftState = o.Enum("ShiftState", rbsoftskkm.dto.enums.ShiftState::fromValue);
        ShiftState = shiftState != null ? shiftState : ShiftState;
        ShiftNumber = o.IntOr("ShiftNumber", ShiftNumber);
        CheckNumber = o.IntOr("CheckNumber", CheckNumber);
        LastCheckNumber = o.IntOr("CheckNumber", LastCheckNumber);
        NumberOfChecks = o.IntOr("NumberOfChecks", NumberOfChecks);
        NumberOfDocuments = o.IntOr("NumberOfDocuments", NumberOfDocuments);
        DocumentsCounter = o.Int("DocumentsCounter");
        DateTime = o.DateOrNull("DateTime");
        ShiftClosingCheckNumber = o.IntOr("ShiftClosingCheckNumber", ShiftClosingCheckNumber);
        ResourcesFn = o.IntOr("ResourcesFn", ResourcesFn);
        FnValidityDate = o.StrOr("FnValidityDate", FnValidityDate);
        CashBalance = o.Dec("CashBalance");
        ReadBacklog(o.Get("Backlog"));
        if (o.Get("FnWarnings").Exists())
            ReadWarnings(o.Get("FnWarnings"));
        else
            ReadWarnings(o.Get("Warnings"));
    }

    /**
     * Шапка документа: организация, РНМ, сайт ФНС, ОФД.
     */
    void ReadHeader(JsonElement h) {
        OrganizationInfo = h.Str("OrganizationInfo");
        FnVatin = h.Str("Vatin");
        RnNumber = h.Str("RnNumber");
        FnFnsUrl = h.Str("FnsUrl");
        FnOfdName = h.Str("OfdOrganizationName");
        FnOfdVatin = h.Str("OfdVatin");
    }

    /**
     * Итоги смены: счётчики, внесения, выемки (GetTotals, документ смены).
     */
    void ReadShiftTotal(JsonElement t) {
        Counter = ReadCounters(t.Get("Counters"));
        ReadShiftIncomeOutcome(t);
    }

    /**
     * Внесения и выемки за смену: ShiftIncome и ShiftOutcome.
     */
    void ReadShiftIncomeOutcome(JsonElement t) {
        ShiftIncomeSum = t.Get("ShiftIncome").Dec("Sum");
        ShiftIncomeCount = t.Get("ShiftIncome").Int("Count");
        ShiftOutcomeSum = t.Get("ShiftOutcome").Dec("Sum");
        ShiftOutcomeCount = t.Get("ShiftOutcome").Int("Count");
    }

    /**
     * Таблица Counter: строка — на каждую операцию, которую прислал сервер.
     */
    static List<Counter> ReadCounters(JsonElement c) {
        var rows = new ArrayList<Counter>();
        AddCounter(rows, "Приход", c.Get("Sales"), c.Get("SalesCorrection"));
        AddCounter(rows, "Возврат прихода", c.Get("SalesReturn"), c.Get("SalesReturnCorrection"));
        AddCounter(rows, "Расход", c.Get("Purchases"), c.Get("PurchasesCorrection"));
        AddCounter(rows, "Возврат расхода", c.Get("PurchasesReturn"), c.Get("PurchasesReturnCorrection"));
        return rows;
    }

    /**
     * Строка счётчиков одной операции. Нет ни операции, ни её коррекции — строка не добавляется.
     */
    private static void AddCounter(List<Counter> rows, String operation, JsonElement data, JsonElement correction) {
        if (!data.Exists() && !correction.Exists())
            return;

        // Скидка и надбавка коррекции затирают скидку и надбавку операции.
        var discount = data.Get("Discount");
        if (correction.Get("Discount").Exists())
            discount = correction.Get("Discount");
        var adding = data.Get("Adding");
        if (correction.Get("Adding").Exists())
            adding = correction.Get("Adding");

        var payments = data.Get("Payments");
        var row = new Counter();
        row.Operation = operation;
        row.Count = data.Int("Count");
        row.Sum = data.Dec("Sum");
        row.SalesCorrectionCount = correction.Int("Count");
        row.SalesCorrectionSum = correction.Dec("Sum");
        row.Cash = payments.Dec("Cash");
        row.Electronically = payments.Dec("Electronically");
        row.Prepaid = payments.Dec("Prepaid");
        row.Credit = payments.Dec("Credit");
        row.Barter = payments.Dec("Barter");
        row.DiscountSum = discount.Dec("Sum");
        row.DiscountCount = discount.Int("Count");
        row.AddingSum = adding.Dec("Sum");
        row.AddingCount = adding.Int("Count");
        rows.add(row);
    }

    /**
     * Документ: чек, отчёт, внесение, слип и т. д. (GET документа, POST cashin / cashout / cash/open / slip).
     */
    void ReadDocument(JsonElement d) {
        ServerTime = d.Date("Date");
        FiscalDatetime = d.Date("FiscalDate");
        ReadOutputParameters(d.Get("OutputParameters"));

        setDocId(d.Str("DocId"));
        FiscalSign = d.Str("FiscalSign");
        FnSerialNumber = d.Str("Fn");
        TaskType = d.Enum("TaskType", CheckType::fromValue);
        PoolId = d.Str("PoolId");
        ResultCode = d.Int("ResultCode");
        ResultDescription = d.Str("ResultDescription");
        IsProcessed = d.Bool("IsProcessed");
        FnFFDVersion = d.Str("FfdVersion");
        DrawerNumber = d.Int("DrawerNumber");
        ServerVersion = d.Str("ServerVersion");
        FnSaleAddress = d.Str("SaleAddress");
        FnSaleLocation = d.Str("SaleLocation");
        ReadHeader(d.Get("DocumentHeader"));
        ReadDevice(d.Get("DeviceInfo"));
        ReadShiftTotal(d.Get("ShiftTotal"));

        // Данные коррекции — в те же свойства, что задаются для печати чека коррекции.
        var correction = d.Get("CorrectionData");
        if (correction.Exists()) {
            CorrectionDataType = correction.Enum("Type", CorrectionTypes::fromValue);
            CorrectionDataDescription = correction.Str("Description");
            CorrectionDataDate = correction.DateOrNull("Date");
            CorrectionDataNumber = correction.Str("Number");
        }

        // Номера и наличные уже могли прийти из выходных параметров отчёта — не затираем нулями.
        ShiftNumber = d.IntOr("ShiftNumber", ShiftNumber);
        CheckNumber = d.IntOr("DocNumber", CheckNumber);
        CheckNumberInShift = d.IntOr("DocNumberInShift", CheckNumberInShift);
        if (d.Get("CashSum").Exists())
            CashBalance = d.Dec("CashSum");

        // Тело чека и коррекции: оплаты, налоги, кассир, СНО — как их прислал сервер.
        if (d.Get("DeviceName").Exists())
            DeviceName = d.Str("DeviceName");
        if (d.Get("TerminalId").Exists())
            TerminalId = d.Str("TerminalId");
        if (d.Get("CashierName").Exists())
            CashierName = d.Str("CashierName");
        else if (d.Get("DocumentHeader").Get("Cashier").Exists())
            CashierName = d.Get("DocumentHeader").Str("Cashier");
        if (d.Get("CashierVatin").Exists())
            CashierVatin = d.Str("CashierVatin");
        if (d.Get("Electronically").Exists())
            IsElectronically = d.Bool("Electronically");
        var taxType = d.Enum("TaxType", TaxSystem::fromValue);
        var taxVariant = d.Enum("TaxVariant", TaxSystem::fromValue);
        TaxVariant = taxType != null ? taxType : taxVariant != null ? taxVariant : TaxVariant;

        var payments = d.Get("Payments");
        if (payments.Exists()) {
            Cash = Pay(payments, "Cash", "Cash");
            ElectronicPayment = Pay(payments, "Electronic", "ElectronicPayment");
            AdvancePayment = Pay(payments, "PrePaid", "AdvancePayment");
            Credit = Pay(payments, "Credit", "Credit");
            CashProvision = Pay(payments, "Barter", "CashProvision");
        }

        SumTaxNone = TaxSum(d, "TaxSumNone", SumTaxNone);
        SumTax0 = TaxSum(d, "TaxSum0", SumTax0);
        SumTax5 = TaxSum(d, "TaxSum5", SumTax5);
        SumTax7 = TaxSum(d, "TaxSum7", SumTax7);
        SumTax10 = TaxSum(d, "TaxSum10", SumTax10);
        SumTax18 = TaxSum(d, "TaxSum18", SumTax18);
        SumTax20 = TaxSum(d, "TaxSum20", SumTax20);
        SumTax22 = TaxSum(d, "TaxSum22", SumTax22);
        SumTax105 = TaxSum(d, "TaxSum105", SumTax105);
        SumTax107 = TaxSum(d, "TaxSum107", SumTax107);
        SumTax110 = TaxSum(d, "TaxSum110", SumTax110);
        SumTax118 = TaxSum(d, "TaxSum118", SumTax118);
        SumTax120 = TaxSum(d, "TaxSum120", SumTax120);
        SumTax122 = TaxSum(d, "TaxSum122", SumTax122);
    }

    /**
     * Сумма оплаты. В сохранённом документе поле называется иначе, чем в запросе печати (PrePaid и AdvancePayment).
     */
    private static BigDecimal Pay(JsonElement payments, String stored, String request) {
        if (payments.Get(stored).Exists())
            return payments.Dec(stored);
        return payments.Dec(request);
    }

    /**
     * Сумма НДС коррекции 1.05. Нет поля в ответе — остаётся {@code current}.
     */
    private static BigDecimal TaxSum(JsonElement d, String name, BigDecimal current) {
        if (d.Get(name).Exists())
            return d.Dec(name);
        return current;
    }

    /**
     * Документ внесения или выемки: общие поля документа и фактическая сумма операции (Sum) — в CashAmount.
     */
    void ReadCashDocument(JsonElement d) {
        ReadDocument(d);
        CashAmount = d.Dec("Sum");
    }

    /**
     * Общие поля результата операции: открытие и закрытие смены, отчёты, чеки.
     */
    void ReadOperationResult(JsonElement r) {
        setDocId(r.Str("docId"));
        ShiftNumber = r.Int("shiftNumber");
        FnSerialNumber = r.Str("fnNumber");
        RnNumber = r.Str("rnNumber");
        FnFnsUrl = r.Str("fnsUrl");
        ServerTime = r.Date("datetime");
        FiscalDatetime = r.Date("fiscalDatetime");
    }

    /**
     * Результат чека и чеков коррекции.
     */
    void ReadFiscalResult(JsonElement r) {
        ReadOperationResult(r);
        FiscalSign = r.Str("fiscalSign");
        CheckNumber = r.Int("fiscalNumber");
    }

    /**
     * Открытие смены
     */
    void ReadOpenShift(JsonElement r) {
        ReadOperationResult(r);
        ReadDevice(r.Get("deviceInfo"));
    }

    /**
     * X-отчёт и отчёт о расчётах
     */
    void ReadReport(JsonElement r) {
        ReadOperationResult(r);
        ReadOutputParameters(r.Get("outputParameters"));
    }

    /**
     * Z-отчёт
     */
    void ReadCloseShift(JsonElement r) {
        ReadOperationResult(r);
        Counter = ReadCounters(r.Get("overallTotals").Get("Counters"));
        ReadShiftIncomeOutcome(r.Get("shiftTotal"));
        ReadDevice(r.Get("deviceInfo"));
    }

    /**
     * Очередь: в ReportValues только эти поля, с описанием.
     * DocState и QueueState остаются кодами.
     */
    void ReadQueueTask(JsonElement r) {
        setDocId(r.StrOr("DocId", getDocId()));
        NumberInQueue = r.Int("NumberInQueue");
        ResultCode = r.Int("ResultCode");
        ResultDescription = r.Str("ResultDescription");
        FiscalSign = r.StrOr("FiscalSign", FiscalSign);
        var date = r.Date("Date");
        ReportValues = List.of(
            QueueRow("DocId", r.Str("DocId"), "Идентификатор документа"),
            QueueRow("DocState", r.Get("DocState").Text(), "Код состояния документа"),
            QueueRow("QueueState", r.Get("QueueState").Text(), "Код состояния очереди"),
            QueueRow("NumberInQueue", r.Get("NumberInQueue").Text(), "Позиция задания в очереди на момент запроса"),
            QueueRow("ResultCode", r.Get("ResultCode").Text(), "Код результата"),
            QueueRow("ResultDescription", r.Str("ResultDescription"), "Описание результата"),
            QueueRow("Date", date.equals(DateTimeMinValue) ? r.Str("Date") : date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")), "Дата и время последнего изменения статуса задачи"),
            QueueRow("FiscalSign", r.Str("FiscalSign"), "Фискальный признак документа"),
            QueueRow("PrintStatusDescription", r.Str("PrintStatusDescription"), "Описание текущего этапа обработки задания"));
    }

    /** Ответ RequestKM */
    void ReadRequestKm(JsonElement r) {
        IsmConnected = r.Bool("ISMConnected");
        FormatChecking = r.Bool("FormatChecking");
        Checking = r.Bool("Checking");
        CheckingResult = r.Bool("CheckingResult");
        if (r.Get("Code").Exists())
            ErrorCode = r.Int("Code");
        if (r.Get("Description").Exists())
            ErrorDescription = r.Str("Description");
    }

    /** Ответ GetProcessingKMResult. */
    void ReadProcessingKm(JsonElement r) {
        Guid = r.StrOr("Guid", Guid);
        KmResult = r.Bool("Result");
        ResultCode = r.Int("ResultCode");
        StatusInfo = OptionalInt(r, "StatusInfo");
        HandleCode = r.Int("HandleCode");
        RequestStatus = r.Int("RequestStatus");
        if (IsObject(r.Get("CodeMarkInfo")))
            CodeMarkInfo = ReadCodeMark(r.Get("CodeMarkInfo"));
    }

    /** Ответ VerifyMarking, VerifyMarkingTsPiot и VerifyMarkingLmcz. */
    void ReadMarkingVerify(JsonElement r) {
        MarkingAnswerCode = r.Int("code");
        MarkingDescription = r.Str("description");
        ReqId = r.Str("reqId");
        ReqTimestamp = r.Long("reqTimestamp");
        MarkingModuleStatus = r.Enum("status", LocalModuleStatus::fromValue);
        RequiresDownload = r.Bool("requiresDownload");
        MarkingLastUpdate = r.Long("lastUpdate");
        MarkingLastSync = r.Long("lastSync");
        IsCheckedOffline = r.Bool("isCheckedOffline");
        MarkingModuleVersion = r.Str("version");
        MarkingModuleId = r.Str("inst");
        MarkingServiceUrl = r.Str("serviceUrl");
        MarkingCodes = r.Get("codes").Items().stream().filter(SkkmConnectorResponse::IsObject).map(SkkmConnectorResponse::ReadCodeMark).toList();
    }

    private static boolean IsObject(JsonElement e) {
        return e.ValueKind == JsonValueKind.Object;
    }

    /**
     * Результат проверки одного кода маркировки.
     */
    private static CodeMarkInfo ReadCodeMark(JsonElement e) {
        var info = new CodeMarkInfo();
        info.Cis = e.Str("cis");
        info.DataMatrix = e.Str("dataMatrix");
        info.Valid = e.Bool("valid");
        info.PrintView = e.Str("printView");
        info.GroupIds = e.Get("groupIds").Items().stream().mapToInt(SkkmConnectorResponse::GroupId).toArray();
        info.Verified = e.Bool("verified");
        info.Realizable = e.Bool("realizable");
        info.Utilised = e.Bool("utilised");
        info.Found = e.Bool("found");
        info.ExpireDate = e.Str("expireDate");
        info.VariableExpirations = Raw(e, "variableExpirations");
        info.ProductionDate = e.Str("productionDate");
        info.ProductWeight = OptionalInt(e, "productWeight");
        info.PrVetDocument = e.Str("prVetDocument");
        info.IsOwner = OptionalBool(e, "isOwner");
        info.ErrorCode = OptionalInt(e, "errorCode");
        info.ServiceCode = e.Str("code");
        info.Message = e.Str("message");
        info.IsTracking = e.Bool("isTracking");
        info.Sold = e.Bool("sold");
        info.Gtin = e.Str("gtin");
        info.PackageType = e.Str("packageType");
        info.Parent = e.Str("parent");
        info.ProducerInn = e.Str("producerInn");
        info.Mrp = OptionalInt(e, "mrp");
        info.GrayZone = e.Bool("grayZone");
        info.Smp = OptionalInt(e, "smp");
        info.IsBlocked = e.Bool("isBlocked");
        info.IsGreyGtin = e.Bool("isGreyGtin");
        info.Ogvs = e.Get("ogvs").Items().stream().map(JsonElement::Text).toArray(String[]::new);
        info.InnerUnitCount = OptionalInt(e, "innerUnitCount");
        info.SoldUnitCount = OptionalInt(e, "soldUnitCount");
        info.ProductionSerialNumber = e.Str("productionSerialNumber");
        info.ProductionBatchNumber = e.Str("productionBatchNumber");
        info.FactorySerialNumber = e.Str("factorySerialNumber");
        info.PackageQuantity = OptionalInt(e, "packageQuantity");
        info.EliminationState = OptionalInt(e, "eliminationState");
        return info;
    }

    /** Номер товарной группы. Не целое число — 0. */
    private static int GroupId(JsonElement item) {
        var id = TryParseInt(item.Text());
        if (id != null)
            return id;
        return 0;
    }

    /** Число из ответа. Нет поля или не число — null. */
    private static Integer OptionalInt(JsonElement e, String name) {
        if (e.Get(name).ValueKind == JsonValueKind.Number)
            return e.Int(name);
        return null;
    }

    /** Логическое из ответа. Нет поля или не true / false — null. */
    private static Boolean OptionalBool(JsonElement e, String name) {
        var kind = e.Get(name).ValueKind;
        if (kind == JsonValueKind.True)
            return true;
        if (kind == JsonValueKind.False)
            return false;
        return null;
    }

    /** Объект или массив — JSON как есть, остальное — текстом. */
    private static String Raw(JsonElement e, String name) {
        var value = e.Get(name);
        if (value.ValueKind == JsonValueKind.Object || value.ValueKind == JsonValueKind.Array)
            return value.GetRawText();
        return value.Text();
    }

    private static ReportValue QueueRow(String key, String value, String description) {
        var row = new ReportValue();
        row.Key = key;
        row.Value = value;
        row.Description = description;
        return row;
    }

    /**
     * Список чеков: строка «Чек N», затем поля чека.
     */
    void ReadCheckList(JsonElement r) {
        var rows = new ArrayList<ReportValue>();
        var number = 1;
        for (var check : r.Items()) {
            var title = new ReportValue();
            title.Key = "Чек " + number++;
            rows.add(title);
            for (var field : check.EnumerateObject()) {
                var row = new ReportValue();
                row.Key = field.Name();
                row.Value = EnumText(field.Name(), field.Value());
                row.Description = ReportFieldDescriptions.ForKey(field.Name());
                rows.add(row);
            }
        }
        ReportValues = rows;
    }

    /**
     * Таблица ReportValues: поле Result, развёрнутое в строки «ключ — значение»
     */
    static List<ReportValue> ToReportValues(JsonElement result) {
        var rows = new ArrayList<ReportValue>();
        AddReportValues(rows, "", result);
        return rows;
    }

    /**
     * Значение — строкой с ключом; объект и массив — их поля, ключ дополняется: «DeviceInfo Model», «Positions [0] Name».
     */
    private static void AddReportValues(List<ReportValue> rows, String key, JsonElement value) {
        if (value.ValueKind == JsonValueKind.Object) {
            for (var property : value.EnumerateObject())
                AddReportValues(rows, ChildKey(key, property.Name()), property.Value());
        } else if (value.ValueKind == JsonValueKind.Array) {
            var index = 0;
            for (var item : value.EnumerateArray()) {
                AddReportValues(rows, ChildKey(key, "[" + index + "]"), item);
                index++;
            }
        } else if (key.length() > 0) {
            var row = new ReportValue();
            row.Key = key;
            row.Value = EnumText(key, value);
            row.Description = ReportFieldDescriptions.ForKey(key);
            rows.add(row);
        }
    }

    private static String ChildKey(String key, String part) {
        return key.length() == 0 ? part : key + " " + part;
    }

    /** Последняя часть ключа ReportValues: у «DeviceInfo Model» — «Model». */
    public static String LastKeyPart(String key) {
        return key.substring(key.lastIndexOf(' ') + 1);
    }

    // Имя поля JSON (последний сегмент ключа ReportValues) и перечисление коннектора.
    private static final Map<String, IntFunction<? extends Enum<?>>> ReportEnums = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    static {
        ReportEnums.put("ShiftState", rbsoftskkm.dto.enums.ShiftState::fromValue);
        ReportEnums.put("TaskType", CheckType::fromValue);
        ReportEnums.put("PaymentType", CheckType::fromValue);
        ReportEnums.put("SentToPrint", QueueTaskStatus::fromValue);
        ReportEnums.put("DeviceClass", rbsoftskkm.dto.enums.DeviceClass::fromValue);
        ReportEnums.put("TimeZone", CheckTimeZone::fromValue);
        ReportEnums.put("Driver", DeviceType::fromValue);
        ReportEnums.put("LicenseStatus", rbsoftskkm.dto.enums.LicenseStatus::fromValue);
        ReportEnums.put("ConfirmationType", KmConfirmationType::fromValue);
        ReportEnums.put("PlannedStatus", MarkingPlannedStatus::fromValue);
        ReportEnums.put("PaymentMethod", ElectronicPaymentMethod::fromValue);
        ReportEnums.put("SignCalculationObject", SignCalculationObject::fromValue);
        ReportEnums.put("SignMethodCalculation", SignMethodCalculation::fromValue);
        ReportEnums.put("MeasureOfQuantity", rbsoftskkm.dto.enums.MeasureOfQuantity::fromValue);
        ReportEnums.put("AgentSign", AgentType::fromValue);
        ReportEnums.put("SignSubjectCalculationAgent", AgentType::fromValue);
        ReportEnums.put("TaxVariant", TaxSystem::fromValue);
        ReportEnums.put("TaxType", TaxSystem::fromValue);
        ReportEnums.put("lineStyle", LineStyle::fromValue);
    }

    /** Число известного перечисления — его имя (у ShiftState значение 2 даёт Opened). Остальное — как в JSON. */
    private static String EnumText(String key, JsonElement value) {
        var text = value.Text();
        if (value.ValueKind != JsonValueKind.Number)
            return text;
        var type = ReportEnums.get(LastKeyPart(key));
        if (type == null)
            return text;
        var number = TryParseInt(text);
        if (number == null)
            return text;
        var item = type.apply(number);
        if (item == null)
            return text;
        return item.name();
    }

    // Целое число из строки: пробелы по краям и знак допустимы. Не число — null.
    static Integer TryParseInt(String text) {
        try {
            return Integer.parseInt(text.strip());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Вид значения JSON. */
    enum JsonValueKind {
        Undefined, Object, Array, String, Number, True, False, Null
    }

    /** Поле объекта JSON. */
    record JsonProperty(String Name, JsonElement Value) {
    }

    /**
     * Чтение полей ответа: {@code s.Int("ShiftNumber")}, {@code s.Get("Warnings")}, {@code list.Items()}.
     */
    static final class JsonElement {
        private static final JsonElement Undefined = new JsonElement(JsonValueKind.Undefined, "", null, null, "");

        final JsonValueKind ValueKind;
        // Строка — значение без кавычек; число — как в ответе.
        private final String _text;
        private final List<JsonProperty> _properties;
        private final List<JsonElement> _items;
        private final String _raw;

        private JsonElement(JsonValueKind kind, String text, List<JsonProperty> properties, List<JsonElement> items, String raw) {
            ValueKind = kind;
            _text = text;
            _properties = properties;
            _items = items;
            _raw = raw;
        }

        /** Пустой элемент: поля нет. */
        static JsonElement Empty() {
            return Undefined;
        }

        /** Разбор текста JSON. Некорректный JSON — JsonException. */
        static JsonElement Parse(String text) throws JsonException {
            var parser = new Parser(text);
            parser.SkipSpace();
            var value = parser.Value(0);
            parser.SkipSpace();
            if (parser.pos != text.length())
                throw new JsonException();
            return value;
        }

        /** Поля объекта по порядку. */
        List<JsonProperty> EnumerateObject() {
            return ValueKind == JsonValueKind.Object ? _properties : List.of();
        }

        /** Элементы массива по порядку. */
        List<JsonElement> EnumerateArray() {
            return ValueKind == JsonValueKind.Array ? _items : List.of();
        }

        /** JSON значения как в ответе. */
        String GetRawText() {
            return _raw;
        }

        /** Вложенное поле по имени без учёта регистра. Нет поля — пустой элемент. */
        JsonElement Get(String name) {
            if (ValueKind != JsonValueKind.Object)
                return Undefined;
            // Обычно имя совпадает точно: сначала ищем его, при повторе имени берётся последнее поле.
            for (var i = _properties.size() - 1; i >= 0; i--)
                if (_properties.get(i).Name().equals(name))
                    return _properties.get(i).Value();
            for (var property : _properties)
                if (property.Name().equalsIgnoreCase(name))
                    return property.Value();
            return Undefined;
        }

        /** Поле есть в ответе и не равно null. */
        boolean Exists() {
            return ValueKind != JsonValueKind.Undefined && ValueKind != JsonValueKind.Null;
        }

        /** Элементы массива. Не массив — пустой список. */
        List<JsonElement> Items() {
            return ValueKind == JsonValueKind.Array ? _items : List.of();
        }

        /** Значение текстом: строка как есть, число как в ответе, логическое — True / False. */
        String Text() {
            return switch (ValueKind) {
                case String, Number -> _text;
                case True -> "True";
                case False -> "False";
                default -> "";
            };
        }

        /** Строка из ответа. Нет поля — пустая строка. */
        String Str(String name) {
            return Get(name).Text();
        }

        /** Число из ответа. Нет поля или не число — 0. */
        BigDecimal Dec(String name) {
            var field = Get(name);
            // Число берётся как в ответе. Строку с числом ("12.5") тоже разбираем.
            try {
                return new BigDecimal(field.Text().strip());
            } catch (NumberFormatException e) {
                return BigDecimal.ZERO;
            }
        }

        int Int(String name) {
            return Dec(name).setScale(0, RoundingMode.DOWN).intValueExact();
        }

        long Long(String name) {
            return Dec(name).setScale(0, RoundingMode.DOWN).longValueExact();
        }

        /** Логическое из ответа. Нет поля — false. */
        boolean Bool(String name) {
            return Get(name).ValueKind == JsonValueKind.True;
        }

        private static final Pattern IsoDate = Pattern.compile(
            "(\\d{4})-(\\d{1,2})-(\\d{1,2})(?:[T ](\\d{1,2}):(\\d{2})(?::(\\d{2})(?:\\.(\\d+))?)?)?\\s*(Z|[+-]\\d{2}:?\\d{2})?",
            Pattern.CASE_INSENSITIVE);

        private static final Pattern CompactDate = Pattern.compile("(\\d{4})(\\d{2})(\\d{2})(\\d{2})(\\d{2})(\\d{2})");

        /** Дата из ответа: ISO ("2026-10-29T10:29:11") или "yyyyMMddHHmmss". Не дата — пустая дата. */
        LocalDateTime Date(String name) {
            var text = Str(name).strip();
            try {
                var m = IsoDate.matcher(text);
                if (m.matches()) {
                    var nanos = 0;
                    if (m.group(7) != null) {
                        var fraction = (m.group(7) + "0000000").substring(0, 7);
                        nanos = Integer.parseInt(fraction) * 100;
                    }
                    var date = LocalDateTime.of(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)),
                        m.group(4) != null ? Integer.parseInt(m.group(4)) : 0, m.group(5) != null ? Integer.parseInt(m.group(5)) : 0,
                        m.group(6) != null ? Integer.parseInt(m.group(6)) : 0, nanos);
                    if (m.group(8) == null)
                        return date;
                    // Дата со смещением переводится в местное время.
                    var zone = m.group(8).equalsIgnoreCase("Z") ? "+00:00" : m.group(8);
                    if (zone.length() == 5)
                        zone = zone.substring(0, 3) + ":" + zone.substring(3);
                    return OffsetDateTime.of(date, java.time.ZoneOffset.of(zone)).atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
                }
                m = CompactDate.matcher(text);
                if (m.matches())
                    return LocalDateTime.of(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)),
                        Integer.parseInt(m.group(4)), Integer.parseInt(m.group(5)), Integer.parseInt(m.group(6)));
            } catch (java.time.DateTimeException e) {
                return DateTimeMinValue;
            }
            return DateTimeMinValue;
        }

        /** Дата из ответа. Нет поля — null. */
        LocalDateTime DateOrNull(String name) {
            return Get(name).Exists() ? Date(name) : null;
        }

        /** Перечисление по числу из ответа. Нет поля или не число — null. */
        <T> T Enum(String name, IntFunction<T> fromValue) {
            var number = TryParseInt(Str(name));
            if (number == null)
                return null;
            return fromValue.apply(number);
        }

        /** Строка из ответа. Нет поля или она пустая — {@code current}. */
        String StrOr(String name, String current) {
            var value = Str(name);
            return !value.equals("") ? value : current;
        }

        /** Число из ответа. Нет поля или оно не больше нуля — {@code current}. */
        int IntOr(String name, int current) {
            var value = Int(name);
            return value > 0 ? value : current;
        }

        // Разбор JSON по RFC 8259.
        private static final class Parser {
            private final String s;
            int pos;

            Parser(String s) {
                this.s = s;
            }

            void SkipSpace() {
                while (pos < s.length() && " \t\r\n".indexOf(s.charAt(pos)) >= 0)
                    pos++;
            }

            JsonElement Value(int depth) throws JsonException {
                if (depth > 64 || pos >= s.length())
                    throw new JsonException();
                var start = pos;
                var ch = s.charAt(pos);
                if (ch == '{') {
                    pos++;
                    var properties = new ArrayList<JsonProperty>();
                    SkipSpace();
                    if (Peek() == '}') {
                        pos++;
                    } else {
                        while (true) {
                            SkipSpace();
                            if (Peek() != '"')
                                throw new JsonException();
                            var name = StringValue();
                            SkipSpace();
                            Expect(':');
                            SkipSpace();
                            properties.add(new JsonProperty(name, Value(depth + 1)));
                            SkipSpace();
                            if (Peek() == ',') {
                                pos++;
                                continue;
                            }
                            Expect('}');
                            break;
                        }
                    }
                    return new JsonElement(JsonValueKind.Object, "", properties, null, s.substring(start, pos));
                }
                if (ch == '[') {
                    pos++;
                    var items = new ArrayList<JsonElement>();
                    SkipSpace();
                    if (Peek() == ']') {
                        pos++;
                    } else {
                        while (true) {
                            SkipSpace();
                            items.add(Value(depth + 1));
                            SkipSpace();
                            if (Peek() == ',') {
                                pos++;
                                continue;
                            }
                            Expect(']');
                            break;
                        }
                    }
                    return new JsonElement(JsonValueKind.Array, "", null, items, s.substring(start, pos));
                }
                if (ch == '"') {
                    var text = StringValue();
                    return new JsonElement(JsonValueKind.String, text, null, null, s.substring(start, pos));
                }
                if (s.startsWith("true", pos)) {
                    pos += 4;
                    return new JsonElement(JsonValueKind.True, "", null, null, "true");
                }
                if (s.startsWith("false", pos)) {
                    pos += 5;
                    return new JsonElement(JsonValueKind.False, "", null, null, "false");
                }
                if (s.startsWith("null", pos)) {
                    pos += 4;
                    return new JsonElement(JsonValueKind.Null, "", null, null, "null");
                }
                var m = NumberPattern.matcher(s).region(pos, s.length());
                if (m.lookingAt() && m.end() > pos) {
                    pos = m.end();
                    var text = s.substring(start, pos);
                    return new JsonElement(JsonValueKind.Number, text, null, null, text);
                }
                throw new JsonException();
            }

            private static final Pattern NumberPattern = Pattern.compile("-?(?:0|[1-9]\\d*)(?:\\.\\d+)?(?:[eE][+-]?\\d+)?");

            private char Peek() throws JsonException {
                if (pos >= s.length())
                    throw new JsonException();
                return s.charAt(pos);
            }

            private void Expect(char ch) throws JsonException {
                if (Peek() != ch)
                    throw new JsonException();
                pos++;
            }

            private String StringValue() throws JsonException {
                Expect('"');
                var sb = new StringBuilder();
                while (true) {
                    var ch = Peek();
                    pos++;
                    if (ch == '"')
                        return sb.toString();
                    if (ch < 0x20)
                        throw new JsonException();
                    if (ch != '\\') {
                        sb.append(ch);
                        continue;
                    }
                    var esc = Peek();
                    pos++;
                    switch (esc) {
                        case '"' -> sb.append('"');
                        case '\\' -> sb.append('\\');
                        case '/' -> sb.append('/');
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> {
                            if (pos + 4 > s.length())
                                throw new JsonException();
                            try {
                                sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16));
                            } catch (NumberFormatException e) {
                                throw new JsonException();
                            }
                            pos += 4;
                        }
                        default -> throw new JsonException();
                    }
                }
            }
        }
    }

    /** Некорректный JSON. */
    static final class JsonException extends Exception {
        JsonException() {
            super("Некорректный JSON");
        }
    }
}
