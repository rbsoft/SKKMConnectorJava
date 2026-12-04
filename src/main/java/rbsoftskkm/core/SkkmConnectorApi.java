package rbsoftskkm.core;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import rbsoftskkm.dto.enums.*;
import rbsoftskkm.dto.results.*;

// Публичные методы — запросы к Серверу ККМ
abstract class SkkmConnectorApi extends SkkmConnectorTransport {
    // ── Сервер и ККТ ──

    /** Проверка доступности сервера ККМ. Не требует передачи ключа доступа (api_key). */
    public CompletableFuture<Boolean> Ping() {
        return Call(Get, "ping", null, r -> {
            Product = r.Str("product");
            ServerVersion = r.Str("version");
        });
    }

    /** Версия сервера ККМ. */
    public CompletableFuture<Boolean> GetVersion() {
        return Call(Get, "version", null, r -> ServerVersion = r.Str("ServerVersion"));
    }

    /** Получение списка зарегистрированных ККТ. */
    public CompletableFuture<Boolean> GetDeviceList() {
        return Call(Get, "kkt/list", null, r ->
            DeviceList = r.Items().stream().map(d -> {
                var device = new DeviceListResponse();
                device.DeviceName = d.Str("DeviceName");
                device.Driver = d.Enum("Driver", DeviceType::fromValue);
                device.Pool = d.Str("Pool");
                device.DeviceStatusDescription = d.Str("DeviceStatusDescription");
                return device;
            }).toArray(DeviceListResponse[]::new));
    }

    /** Список касс в пуле (сервер возвращает имена касс). */
    public CompletableFuture<Boolean> GetDeviceListByPool() {
        return Call(Get, "kkt/list/byPool?pool=" + EscapeDataString(Pool), null, r ->
            DeviceList = r.Items().stream().map(name -> {
                var device = new DeviceListResponse();
                device.DeviceName = name.Text();
                return device;
            }).toArray(DeviceListResponse[]::new))
            .thenApply(ok -> {
                if (ok && DeviceList.length == 0) {
                    ErrorCode = 400;
                    ErrorDescription = "Пул пустой, либо нет такого пула!";
                    return false;
                }
                return ok;
            });
    }

    /** Получение подробной информации об устройстве ККТ. */
    public CompletableFuture<Boolean> GetKktInfo() {
        return Call(Get, "kkt?" + DeviceQuery(), null, this::ReadKktInfo);
    }

    /** Получение расширенного статуса ККТ. */
    public CompletableFuture<Boolean> GetStatus() {
        return Call(Get, "kkt/status?" + DeviceQuery(), null, this::ReadStatus);
    }

    /** Получение краткого статуса смены и очереди ОФД. */
    public CompletableFuture<Boolean> GetShiftStatus() {
        return Call(Get, "kkt/shift/status?" + DeviceQuery(), null, r -> {
            ShiftNumber = r.Int("ShiftNumber");
            CheckNumber = r.Int("CheckNumber");
            ShiftState = r.Enum("ShiftState", rbsoftskkm.dto.enums.ShiftState::fromValue);
            ReadBacklog(r.Get("Backlog"));
        });
    }

    /** Получение максимальной ширины строки чека устройства. */
    public CompletableFuture<Boolean> GetLineLength() {
        return Call(Get, "kkt/lineLength?" + DeviceQuery(), null, r -> {
            DeviceLineLength = r.Int("LineLength");
            DeviceLineLengthPixels = r.Int("LineLengthPixels");
        });
    }

    /** Получение счётчиков за смену. */
    public CompletableFuture<Boolean> GetTotals() {
        return Call(Get, "kkt/counters/shift?" + DeviceQuery(), null, r -> {
            ReadShiftTotal(r);
            ShiftNumber = r.IntOr("ShiftNumber", ShiftNumber);
            if (r.Get("CashDrawer").Exists())
                CashBalance = r.Get("CashDrawer").Dec("Sum");
        });
    }

    /** Получение необнуляемых (накопительных) счётчиков ККТ. */
    public CompletableFuture<Boolean> GetOverall() {
        return Call(Get, "kkt/counters/overall?" + DeviceQuery(), null, r -> {
            Counter = ReadCounters(r.Get("Counters"));
            NonZeroSum = r.Get("Counters").Get("Sales").Dec("Sum");
            if (r.Get("CashDrawer").Exists())
                CashAmount = r.Get("CashDrawer").Dec("Sum"); // наличные в ящике после GetOverall — в CashAmount
        });
    }

    // ── Смена и отчёты ──

    /** Открытие кассовой смены. */
    public CompletableFuture<Boolean> OpenShift() {
        return Call(Post, "shift/open", CheckBase(), this::ReadOpenShift);
    }

    /** Асинхронное открытие смены. */
    public CompletableFuture<Boolean> OpenShiftAsync() {
        return PostTask("shift/open/async", CheckBase());
    }

    /** Закрытие кассовой смены (Z-отчёт). */
    public CompletableFuture<Boolean> CloseShift() {
        return Call(Post, "shift/z", CheckBase(), this::ReadCloseShift);
    }

    /** Асинхронное закрытие смены. */
    public CompletableFuture<Boolean> CloseShiftAsync() {
        return PostTask("shift/z/async", CheckBase());
    }

    /** Формирование X-отчёта (без закрытия смены). */
    public CompletableFuture<Boolean> ReportX() {
        return Call(Post, "shift/x", CheckBase(), this::ReadReport);
    }

    /** Асинхронный X-отчёт. */
    public CompletableFuture<Boolean> ReportXAsync() {
        return PostTask("shift/x/async", CheckBase());
    }

    /** Формирование отчёта о текущем состоянии расчётов. */
    public CompletableFuture<Boolean> ReportSettlement() {
        return Call(Post, "report/settlement", CheckBase(), this::ReadReport);
    }

    /** Асинхронный отчёт о состоянии расчётов. */
    public CompletableFuture<Boolean> ReportSettlementAsync() {
        return PostTask("report/settlement/async", CheckBase());
    }

    /** Возвращает результат открытия смены по идентификатору документа (docId). */
    public CompletableFuture<Boolean> GetOpenShiftResult() {
        return GetDocument("shift/open");
    }

    /** Возвращает Z-отчёт по идентификатору документа (docId). */
    public CompletableFuture<Boolean> GetCloseShiftResult() {
        return GetDocument("shift/z");
    }

    /** Возвращает X-отчёт по идентификатору документа (docId). */
    public CompletableFuture<Boolean> GetReportXResult() {
        return GetDocument("shift/x");
    }

    /** Возвращает отчёт о состоянии расчётов по идентификатору документа (docId). */
    public CompletableFuture<Boolean> GetReportSettlementResult() {
        return GetDocument("report/settlement");
    }

    /** Список открытий смен. Обязателен DeviceName; FromDate/ToDate/ShiftNumber/IsProcessed — по желанию. */
    public CompletableFuture<Boolean> GetOpenShiftList() {
        return GetReportList("shift/open/list");
    }

    /** Список Z-отчётов. Обязателен DeviceName; FromDate/ToDate/ShiftNumber/IsProcessed — по желанию. */
    public CompletableFuture<Boolean> GetCloseShiftList() {
        return GetReportList("shift/z/list");
    }

    /** Список X-отчётов. Обязателен DeviceName; FromDate/ToDate/ShiftNumber/IsProcessed — по желанию. */
    public CompletableFuture<Boolean> GetReportXList() {
        return GetReportList("shift/x/list");
    }

    /** Список отчётов о состоянии расчётов. Обязателен DeviceName; FromDate/ToDate/ShiftNumber/IsProcessed — по желанию. */
    public CompletableFuture<Boolean> GetReportSettlementList() {
        return GetReportList("report/settlement/list");
    }

    // ── Чеки ──

    /** Печать кассового чека. */
    public CompletableFuture<Boolean> PrintCheck() {
        return Call(Post, "check", CheckBody(), this::ReadFiscalResult);
    }

    /** Асинхронно поставить фискальный чек в очередь печати. */
    public CompletableFuture<Boolean> PrintCheckAsync() {
        return PostTask("check/async", CheckBody());
    }

    /** Возвращает результат операции по идентификатору документа (docId). */
    public CompletableFuture<Boolean> GetCheck() {
        return GetDocument("check");
    }

    /** Список чеков. Обязателен DeviceName; FromDate/ToDate/ShiftNumber/IsProcessed — по желанию. */
    public CompletableFuture<Boolean> GetCheckList() {
        return GetReportList("check/list", this::ReadCheckList);
    }

    /** Получение фискального признака (ФП) по номеру фискального документа (ФД). */
    public CompletableFuture<Boolean> GetFiscalSign() {
        return Call(Get, "check/fiscalSign?docNumber=" + CheckNumber + "&" + DeviceQuery(), null, r -> {
            if (_ok)
                FiscalSign = r.Text();
        });
    }

    /** Печать копии чека по идентификатору документа. */
    public CompletableFuture<Boolean> PrintCheckCopy() {
        return Call(Post, "check/copy", Obj(F("DeviceName", DeviceName), F("DocId", getDocId())));
    }

    /** Печать копии последнего чека. */
    public CompletableFuture<Boolean> PrintCheckCopyLast() {
        return Call(Post, "check/copy/last?" + DeviceQuery());
    }

    // ── Чеки коррекции ──

    /** Печать чека коррекции для ФФД 1.2. */
    public CompletableFuture<Boolean> PrintCheckCorrection120() {
        return Call(Post, "correction120", CheckBody(), this::ReadFiscalResult);
    }

    /** Асинхронно печатает чек коррекции для ФФД 1.2. */
    public CompletableFuture<Boolean> PrintCheckCorrection120Async() {
        return PostTask("correction120/async", CheckBody());
    }

    /** Печать чека коррекции для ФФД 1.0.5. */
    public CompletableFuture<Boolean> PrintCheckCorrection105() {
        return Call(Post, "correction105", Correction105Body(), this::ReadFiscalResult);
    }

    /** Асинхронно ставит печать чека коррекции для ФФД 1.0.5. */
    public CompletableFuture<Boolean> PrintCheckCorrection105Async() {
        return PostTask("correction105/async", Correction105Body());
    }

    /** Возвращает чек коррекции ФФД 1.2 по идентификатору документа (docId). */
    public CompletableFuture<Boolean> GetCorrection120() {
        return GetDocument("correction120");
    }

    /** Список чеков коррекции ФФД 1.2. Обязателен DeviceName; FromDate/ToDate/ShiftNumber/IsProcessed — по желанию. */
    public CompletableFuture<Boolean> GetCorrection120List() {
        return GetReportList("correction120/list", this::ReadCheckList);
    }

    /** Возвращает чек коррекции ФФД 1.0.5 по идентификатору документа (docId). */
    public CompletableFuture<Boolean> GetCorrection105() {
        return GetDocument("correction105");
    }

    /** Список чеков коррекции ФФД 1.0.5. Обязателен DeviceName; FromDate/ToDate/ShiftNumber/IsProcessed — по желанию. */
    public CompletableFuture<Boolean> GetCorrection105List() {
        return GetReportList("correction105/list", this::ReadCheckList);
    }

    // ── Деньги ──

    /** Регистрация операции внесения наличных в денежный ящик. */
    public CompletableFuture<Boolean> CashIn() {
        return Call(Post, "cashin", CashBody(), this::ReadCashDocument);
    }

    /** Асинхронное внесение наличных. */
    public CompletableFuture<Boolean> CashInAsync() {
        return PostTask("cashin/async", CashBody());
    }

    /** Регистрация операции выемки наличных из денежного ящика. */
    public CompletableFuture<Boolean> CashOut() {
        return Call(Post, "cashout", CashBody(), this::ReadCashDocument);
    }

    /** Асинхронная выемка наличных. */
    public CompletableFuture<Boolean> CashOutAsync() {
        return PostTask("cashout/async", CashBody());
    }

    /** Возвращает результат операции внесения наличных по идентификатору операции (docId). */
    public CompletableFuture<Boolean> GetCashIn() {
        return GetDocument("cashin", this::ReadCashDocument);
    }

    /** Список внесений. Обязателен DeviceName; FromDate/ToDate/ShiftNumber/IsProcessed — по желанию. */
    public CompletableFuture<Boolean> GetCashInList() {
        return GetReportList("cashin/list");
    }

    /** Возвращает результат операции выемки наличных по идентификатору операции (docId). */
    public CompletableFuture<Boolean> GetCashOut() {
        return GetDocument("cashout", this::ReadCashDocument);
    }

    /** Список выемок. Обязателен DeviceName; FromDate/ToDate/ShiftNumber/IsProcessed — по желанию. */
    public CompletableFuture<Boolean> GetCashOutList() {
        return GetReportList("cashout/list");
    }

    /** Открытие денежного ящика. */
    public CompletableFuture<Boolean> OpenCashdrawer() {
        return Call(Post, "cash/open", CheckBase(), this::ReadDocument);
    }

    /** Получение остатка наличных в денежном ящике. */
    public CompletableFuture<Boolean> GetCash() {
        return Call(Get, "cash?" + DeviceQuery(), null, r -> CashBalance = r.Dec("Sum"));
    }

    // ── Нефискальный документ ──

    /** Печать нефискального документа. */
    public CompletableFuture<Boolean> PrintSlip() {
        return Call(Post, "slip", SlipBody(), this::ReadDocument);
    }

    /** Асинхронно поставить нефискальный документ в очередь печати. */
    public CompletableFuture<Boolean> PrintSlipAsync() {
        return PostTask("slip/async", SlipBody());
    }

    /** Получение слипа по идентификатору документа. */
    public CompletableFuture<Boolean> GetSlip() {
        return GetDocument("slip");
    }

    /** Список слипов. Обязателен DeviceName; FromDate/ToDate/ShiftNumber/IsProcessed — по желанию. */
    public CompletableFuture<Boolean> GetSlipList() {
        return GetReportList("slip/list");
    }

    // ── Маркировка ──

    /** Открытие сессии регистрации (проверки) кодов маркировки на ККТ. */
    public CompletableFuture<Boolean> OpenSessionRegistrationKM() {
        return Call(Post, "marking/session/open", Obj(F("DeviceName", DeviceName)));
    }

    /** Закрытие сессии регистрации (проверки) кодов маркировки на ККТ. */
    public CompletableFuture<Boolean> CloseSessionRegistrationKM() {
        return Call(Post, "marking/session/close", Obj(F("DeviceName", DeviceName)));
    }

    /** Локальная проверка кода маркировки на ККТ (ФФД 1.2). Код запроса (Guid) каждый раз новый. */
    public CompletableFuture<Boolean> RequestKM() {
        Guid = UUID.randomUUID().toString();
        return Call(Post, "marking/km/request", RequestKmBody(), this::ReadRequestKm);
    }

    /** Получение результата проверки кода маркировки в ОИСМ. */
    public CompletableFuture<Boolean> GetProcessingKMResult() {
        return Call(Get, "marking/km/result?" + DeviceQuery(), null, this::ReadProcessingKm);
    }

    /**
     * Подтверждение, будет ли ранее проверенный код маркировки фактически включён в документ реализации.
     * Действительно только в рамках открытой сессии регистрации.
     */
    public CompletableFuture<Boolean> ConfirmKM() {
        return Call(Post, "marking/km/confirm", Obj(
            F("DeviceName", DeviceName), F("GUID", Guid), F("ConfirmationType", ConfirmationType.getValue())));
    }

    /** Проверка кода маркировки через внешний сервис. */
    public CompletableFuture<Boolean> VerifyMarking() {
        return Call(Post, "marking/km/verify", Obj(F("DeviceName", DeviceName), F("Codes", CodeList())), this::ReadMarkingVerify);
    }

    /** Проверка кода маркировки через ТС ПИоТ. */
    public CompletableFuture<Boolean> VerifyMarkingTsPiot() {
        return Call(Post, "marking/km/tspiot/verify", Obj(F("DeviceName", DeviceName), F("Codes", CodeList())), this::ReadMarkingVerify);
    }

    /** Проверка кода маркировки через ЛМ ЧЗ. */
    public CompletableFuture<Boolean> VerifyMarkingLmcz() {
        return Call(Post, "marking/km/lmcz/verify", Obj(F("DeviceName", DeviceName), F("Codes", CodeList())), this::ReadMarkingVerify);
    }

    // ── Задания и очередь ──

    /** Возвращает статус выполнения задания по идентификатору документа (docId). */
    public CompletableFuture<Boolean> GetTaskStatus() {
        return Call(Get, "task/status?" + IdQuery(), null, r -> {
            DateTime = r.Date("Date");
            SentToPrint = r.Enum("SentToPrint", QueueTaskStatus::fromValue);
            NumberInQueue = r.Int("NumberInQueue");
            QueueSize = r.Int("QueueSize");
            TaskType = r.Enum("TaskType", CheckType::fromValue);
            PoolId = r.Str("PoolId");
            ResultCode = r.Int("ResultCode");
            ResultDescription = r.Str("ResultDescription");
            ReadHeader(r.Get("DocumentHeader"));
            DeviceSerialNumber = r.Get("DocumentHeader").Str("SerialNumber");
            FnSerialNumber = r.Get("DocumentHeader").Str("Fn");
            FiscalSign = r.StrOr("FiscalSign", FiscalSign);
            CheckNumber = r.IntOr("DocNumber", CheckNumber);
            ShiftNumber = r.IntOr("ShiftNumber", ShiftNumber);
            setDocId(r.StrOr("DocId", getDocId()));
            DeviceName = r.StrOr("DeviceName", DeviceName);
            if (r.Get("DocumentHeader").Get("Cashier").Exists())
                CashierName = r.Get("DocumentHeader").Str("Cashier");
        });
    }

    /** Состояние задания в очереди. В ReportValues девять строк статуса, не весь JSON задания. */
    public CompletableFuture<Boolean> GetQueueTask() {
        return Call(Get, "queue/task?taskId=" + EscapeDataString(getDocId()), null, this::ReadQueueTask);
    }
}
