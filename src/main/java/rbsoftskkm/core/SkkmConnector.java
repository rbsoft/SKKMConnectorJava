package rbsoftskkm.core;

import java.util.concurrent.CompletableFuture;

abstract class SkkmConnectorBase {
    final Object _callLock = new Object();
    CompletableFuture<?> _callCts;
    boolean _disposed;

    /**
     * Адрес сервера ККМ в виде хост:порт (например, "localhost:4398").
     * Порт можно опустить — тогда используется 4398. Можно менять между запросами.
     */
    public String Address = "localhost:4398";

    /** Токен авторизации (заголовок api_key). Можно менять между запросами. */
    public String Token = "";

    /** Идентификатор терминала. */
    public String TerminalId = "";

    /** Имя устройства. */
    public String DeviceName = "";

    /** Имя пула устройств. */
    public String Pool = "";

    /** Имя (ФИО) кассира. Сохраняется между запросами: Clear и NewCheck его не сбрасывают. */
    public String CashierName = "";

    /** ИНН кассира (при наличии). Сохраняется между запросами: Clear и NewCheck его не сбрасывают. */
    public String CashierVatin = "";

    SkkmConnectorBase() {
    }
}

/**
 * Коннектор Сервера ККМ. Один экземпляр — одна сессия.
 */
public final class SkkmConnector extends SkkmConnectorApi implements AutoCloseable {
    /** Создаёт коннектор. */
    public SkkmConnector() {
    }

    /** Отменяет текущий HTTP-запрос к серверу ККМ. */
    public void Cancel() {
        synchronized (_callLock) {
            if (_callCts != null)
                _callCts.cancel(true);
        }
    }

    /** Освобождает HTTP-соединение с сервером ККМ. После этого экземпляр использовать нельзя. */
    public void Dispose() {
        if (_disposed)
            return;
        _disposed = true;
        Cancel();
        _http.close();
    }

    /** То же, что {@link #Dispose()}: для try-with-resources. */
    @Override
    public void close() {
        Dispose();
    }
}
