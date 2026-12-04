package rbsoftskkm.core;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import rbsoftskkm.dto.enums.*;
import rbsoftskkm.dto.results.*;

// Выходные свойства
abstract class SkkmConnectorOutput extends SkkmConnectorBase {
    /** Пустая дата: 01.01.0001 00:00:00. */
    public static final LocalDateTime DateTimeMinValue = LocalDateTime.of(1, 1, 1, 0, 0);

    // ── Результат вызова: Success, Code, Description ──

    // Успех последнего вызова (Success из ответа). Наружу — результатом метода и ErrorCode.
    boolean _ok;

    /** Код ошибки сервера. 0 — нет ошибки. */
    public int ErrorCode;

    /** Текст ошибки сервера. */
    public String ErrorDescription = "";

    // ── Таблицы ──

    /** Таблица «ключ — значение — описание»: поле Result ответа, развёрнутое в строки. */
    public List<ReportValue> ReportValues = List.of();

    /**
     * Счётчики по типам операций
     * после {@link SkkmConnector#GetTotals} и отчётов о смене — за смену, после {@link SkkmConnector#GetOverall} — необнуляемые.
     * Строка есть только для операции, которую прислал сервер.
     */
    public List<Counter> Counter = List.of();

    /** Список ККТ — GetDeviceList, GetDeviceListByPool. */
    public DeviceListResponse[] DeviceList = new DeviceListResponse[0];

    /** Лицензии ККТ — ReadDevice. */
    public List<KktLicense> KktLicenses = List.of();

    // ── Документ и смена: ReadDocument, ReadOperationResult, ReadOutputParameters, ReadShiftTotal ──

    /**
     * Идентификатор документа (docId). В ответе — id созданного документа. На входе — id для запросов
     * по документу, а в {@link SkkmConnector#PrintCheckCorrection105} — id для повторной печати (передаётся,
     * только если задан явно, а не остался от прошлого ответа).
     */
    public String getDocId() {
        return _docId;
    }

    /** См. {@link #getDocId()}. */
    public void setDocId(String value) {
        _docId = value;
        _docIdFromResponse = false;
    }

    private String _docId = "";

    // true — DocId записан из ответа сервера; сбрасывается, когда DocId присваивают снаружи.
    boolean _docIdFromResponse;

    /** DocId, заданный явно (не оставшийся от прошлого ответа), или null. */
    String ExplicitDocId() {
        return !_docIdFromResponse && _docId.length() > 0 ? _docId : null;
    }

    /** Фискальный признак документа. */
    public String FiscalSign = "";

    /** Дата и время документа по часам ФН. */
    public LocalDateTime FiscalDatetime = DateTimeMinValue;

    /** Номер смены. */
    public int ShiftNumber;

    /** Состояние смены. */
    public ShiftState ShiftState;

    /** Номер фискального документа (ФД). */
    public int CheckNumber;

    /** Номер последнего фискального документа (из выходных параметров смены и отчётов). */
    public int LastCheckNumber;

    /** Номер чека за смену. */
    public int CheckNumberInShift;

    /** Количество кассовых чеков за смену. */
    public int NumberOfChecks;

    /** Количество документов за смену. */
    public int NumberOfDocuments;

    /** Количество чеков и чеков коррекции со всеми признаками расчётов (выходные параметры документа смены). */
    public int DocumentsCounter;

    /** Номер чека закрытия смены. */
    public int ShiftClosingCheckNumber;

    /** Остаток наличных в денежном ящике. */
    public BigDecimal CashBalance = BigDecimal.ZERO;

    /** Необнуляемая сумма продаж — GetOverall. */
    public BigDecimal NonZeroSum = BigDecimal.ZERO;

    /** Сумма внесений за смену. */
    public BigDecimal ShiftIncomeSum = BigDecimal.ZERO;

    /** Количество внесений за смену. */
    public int ShiftIncomeCount;

    /** Сумма выемок за смену. */
    public BigDecimal ShiftOutcomeSum = BigDecimal.ZERO;

    /** Количество выемок за смену. */
    public int ShiftOutcomeCount;

    /** Номер денежного ящика. */
    public int DrawerNumber;

    /**
     * Признак обработки. Вход списков: null — параметр isProcessed не уходит,
     * true / false — фильтр. Выход документа: признак успешной обработки из ответа.
     */
    public Boolean IsProcessed;

    /** Версия ФФД документа. */
    public String FnFFDVersion = "";

    /** Тип документа. */
    public CheckType TaskType;

    /** Пул документа. */
    public String PoolId = "";

    /** Код результата обработки документа. */
    public int ResultCode;

    /** Описание результата обработки документа. */
    public String ResultDescription = "";

    // ── Задание в очереди: GetTaskStatus ──

    /** Статус отправки задания на печать. */
    public QueueTaskStatus SentToPrint;

    /** Позиция задания в очереди. */
    public int NumberInQueue;

    /** Размер очереди. */
    public int QueueSize;

    /**
     * Дата и время: постановки задания в обработку (GetTaskStatus) или формирования документа
     * (выходные параметры смены и отчётов — открытие и закрытие смены, X-отчёт, отчёт о расчётах).
     */
    public LocalDateTime DateTime;

    // ── ФН и организация: ReadHeader, блок Fn в ReadKktInfo, ReadWarnings, ReadBacklog ──

    /** Номер ФН. */
    public String FnSerialNumber = "";

    /** Регистрационный номер ККТ (РНМ). */
    public String RnNumber = "";

    /** Адрес сайта ФНС. */
    public String FnFnsUrl = "";

    /** Срок действия ФН. */
    public String FnValidityDate = "";

    /** Остаток ресурса ФН в днях. */
    public int ResourcesFn;

    /** Название организации. */
    public String OrganizationInfo = "";

    /** ИНН организации. */
    public String FnVatin = "";

    /** Наименование ОФД. */
    public String FnOfdName = "";

    /** ИНН ОФД. */
    public String FnOfdVatin = "";

    /** Адрес расчётов. */
    public String FnSaleAddress = "";

    /** Место расчётов. */
    public String FnSaleLocation = "";

    /** Критическая ошибка ФН. */
    public boolean FnWarningsIsCriticalError;

    /** Память ФН переполнена. */
    public boolean FnWarningsIsMemoryOverflow;

    /** Требуется срочная замена ФН. */
    public boolean FnWarningsIsNeedReplacement;

    /** Превышено время ожидания ответа от ОФД. */
    public boolean FnWarningsIsOfdTimeout;

    /** Исчерпан ресурс ФН. */
    public boolean FnWarningsIsResourceExhausted;

    /** Количество непереданных в ОФД документов. */
    public long BacklogDocumentsCounter;

    /** Номер первого непереданного документа. */
    public long BacklogDocumentFirstNumber;

    /** Дата и время первого непереданного документа. */
    public LocalDateTime BacklogDocumentFirstDateTime;

    // ── Статус ККТ: ReadStatus ──

    /** ФН присутствует. */
    public boolean IsFnPresent;

    /** ФН в состоянии ошибки. */
    public boolean IsFnError;

    /** Информационная система маркировки недоступна. */
    public boolean IsIsmDisconnected;

    /** Оператор фискальных данных недоступен. */
    public boolean IsOfdDisconnected;

    /** Смена открыта. */
    public boolean IsShiftOpened;

    /** Смена истекла. */
    public boolean IsShiftExpired;

    /** Денежный ящик открыт. */
    public boolean IsDrawerOpened;

    /** Наличие чековой ленты. */
    public boolean IsCheckPaperPresent;

    /** Наличие контрольной ленты. */
    public boolean IsControlPaperPresent;

    /** Сумма выручки за смену. */
    public BigDecimal TotalSum = BigDecimal.ZERO;

    /** Время открытия смены. */
    public LocalDateTime OpenShiftDate;

    /** Время на Сервере ККМ: время получения статуса (GetStatus) или документа (печать, отчёты, получение документа). */
    public LocalDateTime ServerTime = DateTimeMinValue;

    /** Время в часах ККТ. */
    public LocalDateTime DeviceTime = DateTimeMinValue;

    /** Описание ошибки устройства по данным драйвера. */
    public String ErrorCodeDescription = "";

    /** Статус лицензии Сервера ККМ. */
    public LicenseStatus LicenseStatus;

    // ── ККТ и драйвер: ReadDevice, блок Driver в ReadKktInfo, GetLineLength ──

    /** Модель ККТ. */
    public String DeviceModel = "";

    /** Заводской номер ККТ. */
    public String DeviceSerialNumber = "";

    /** Версия прошивки ККТ. */
    public String DeviceFirmwareVersion = "";

    /** Версия конфигурации прошивки ККТ. */
    public String DeviceConfigurationVersion = "";

    /** Версия ФФД. */
    public String DeviceFfdVersion = "";

    /** Версия ФФД ФН. */
    public String DeviceFnFfdVersion = "";

    /** Тип устройства. */
    public DeviceClass DeviceClass;

    /** Часовая зона ККТ. */
    public CheckTimeZone DeviceTimeZone;

    /** Фискальный режим ККТ. */
    public boolean DeviceIsFiscal;

    /** Ширина строки чека в символах. */
    public int DeviceLineLength;

    /** Ширина печатной области в пикселях. */
    public int DeviceLineLengthPixels;

    /** Тип драйвера. */
    public String DriverType = "";

    /** Версия драйвера. */
    public String DriverVersion = "";

    /** Производитель драйвера. */
    public String DriverVendor = "";

    // ── Сервер: Ping, GetVersion ──

    /** Версия Сервера ККМ. */
    public String ServerVersion = "";

    /** Наименование продукта Сервера ККМ. */
    public String Product = "";

    // ── Маркировка: RequestKM, GetProcessingKMResult, VerifyMarking ──

    /** Связь с ОИСМ есть на момент запроса. */
    public boolean IsmConnected;

    /** Формат кода маркировки корректен. */
    public boolean FormatChecking;

    /** Код маркировки проверен фискальным накопителем. */
    public boolean Checking;

    /** Результат проверки кода маркировки фискальным накопителем положительный. */
    public boolean CheckingResult;

    /** Итог проверки кода маркировки в ОИСМ (поле Result). */
    public boolean KmResult;

    /** Статус информации о коде маркировки (тег 2109). */
    public Integer StatusInfo;

    /** Код обработки запроса (тег 2105). */
    public int HandleCode;

    /** Статус получения результата от ОИСМ: 0 — получен, 1 — ещё нет, 2 — не может быть получен. */
    public int RequestStatus;

    /** Результат совместной онлайн-проверки одного кода. */
    public CodeMarkInfo CodeMarkInfo;

    /** Код результата обращения к сервису проверки кодов. */
    public int MarkingAnswerCode;

    /** Описание результата проверки кодов. */
    public String MarkingDescription = "";

    /** Идентификатор запроса в сервисе проверки. */
    public String ReqId = "";

    /** Время проверки, Unix-время в миллисекундах. */
    public long ReqTimestamp;

    /** Статус локального модуля. */
    public LocalModuleStatus MarkingModuleStatus;

    /** Нужно скачать или обновить локальную базу модуля. */
    public boolean RequiresDownload;

    /** Время последнего обновления локальной базы. 0 — нет данных. */
    public long MarkingLastUpdate;

    /** Время последней синхронизации с ГИС МТ. 0 — нет данных. */
    public long MarkingLastSync;

    /** Проверка выполнена офлайн через локальный модуль. */
    public boolean IsCheckedOffline;

    /** Версия локального модуля. */
    public String MarkingModuleVersion = "";

    /** Идентификатор экземпляра локального модуля. */
    public String MarkingModuleId = "";

    /** Адрес локального модуля, к которому было обращение. */
    public String MarkingServiceUrl = "";

    /** Результаты проверки по каждому коду. */
    public List<CodeMarkInfo> MarkingCodes = List.of();

    // Свойства, которые одновременно вход и выход: их тоже сбрасывает каждый ответ.
    // DocId, ShiftNumber, CheckNumber, IsProcessed — здесь; CashAmount — в SkkmConnectorInput.ResetResponse.

    // Выходные свойства: все поля результата и вход-выход. Новое выходное поле добавляйте и сюда.

    /**
     * Сброс выходных свойств перед разбором ответа: строки — "", списки — пустые, остальное — значение по умолчанию.
     */
    void ResetResponse() {
        ErrorCode = 0;
        ErrorDescription = "";
        ReportValues = List.of();
        Counter = List.of();
        DeviceList = new DeviceListResponse[0];
        KktLicenses = List.of();
        FiscalSign = "";
        FiscalDatetime = DateTimeMinValue;
        ShiftState = null;
        LastCheckNumber = 0;
        CheckNumberInShift = 0;
        NumberOfChecks = 0;
        NumberOfDocuments = 0;
        DocumentsCounter = 0;
        ShiftClosingCheckNumber = 0;
        CashBalance = BigDecimal.ZERO;
        NonZeroSum = BigDecimal.ZERO;
        ShiftIncomeSum = BigDecimal.ZERO;
        ShiftIncomeCount = 0;
        ShiftOutcomeSum = BigDecimal.ZERO;
        ShiftOutcomeCount = 0;
        DrawerNumber = 0;
        FnFFDVersion = "";
        TaskType = null;
        PoolId = "";
        ResultCode = 0;
        ResultDescription = "";
        SentToPrint = null;
        NumberInQueue = 0;
        QueueSize = 0;
        DateTime = null;
        FnSerialNumber = "";
        RnNumber = "";
        FnFnsUrl = "";
        FnValidityDate = "";
        ResourcesFn = 0;
        OrganizationInfo = "";
        FnVatin = "";
        FnOfdName = "";
        FnOfdVatin = "";
        FnSaleAddress = "";
        FnSaleLocation = "";
        FnWarningsIsCriticalError = false;
        FnWarningsIsMemoryOverflow = false;
        FnWarningsIsNeedReplacement = false;
        FnWarningsIsOfdTimeout = false;
        FnWarningsIsResourceExhausted = false;
        BacklogDocumentsCounter = 0;
        BacklogDocumentFirstNumber = 0;
        BacklogDocumentFirstDateTime = null;
        IsFnPresent = false;
        IsFnError = false;
        IsIsmDisconnected = false;
        IsOfdDisconnected = false;
        IsShiftOpened = false;
        IsShiftExpired = false;
        IsDrawerOpened = false;
        IsCheckPaperPresent = false;
        IsControlPaperPresent = false;
        TotalSum = BigDecimal.ZERO;
        OpenShiftDate = null;
        ServerTime = DateTimeMinValue;
        DeviceTime = DateTimeMinValue;
        ErrorCodeDescription = "";
        LicenseStatus = null;
        DeviceModel = "";
        DeviceSerialNumber = "";
        DeviceFirmwareVersion = "";
        DeviceConfigurationVersion = "";
        DeviceFfdVersion = "";
        DeviceFnFfdVersion = "";
        DeviceClass = null;
        DeviceTimeZone = null;
        DeviceIsFiscal = false;
        DeviceLineLength = 0;
        DeviceLineLengthPixels = 0;
        DriverType = "";
        DriverVersion = "";
        DriverVendor = "";
        ServerVersion = "";
        Product = "";
        IsmConnected = false;
        FormatChecking = false;
        Checking = false;
        CheckingResult = false;
        KmResult = false;
        StatusInfo = null;
        HandleCode = 0;
        RequestStatus = 0;
        CodeMarkInfo = null;
        MarkingAnswerCode = 0;
        MarkingDescription = "";
        ReqId = "";
        ReqTimestamp = 0;
        MarkingModuleStatus = null;
        RequiresDownload = false;
        MarkingLastUpdate = 0;
        MarkingLastSync = 0;
        IsCheckedOffline = false;
        MarkingModuleVersion = "";
        MarkingModuleId = "";
        MarkingServiceUrl = "";
        MarkingCodes = List.of();
        _docId = "";
        _docIdFromResponse = false;
        ShiftNumber = 0;
        CheckNumber = 0;
        IsProcessed = null;
    }
}
