# SKKM Connector Java

Библиотека `SkkmConnector` — обёртка над REST API для приложений на Java (JDK 21).

## Возможности

- **Полное покрытие REST API Сервера ККМ 4.0**.
- **Объектный доступ к функциям Сервера ККМ** — программисту нет необходимости выполнять запросы к REST API, требуется создать объект `SkkmConnector` и вызывать его методы.

Полный список методов и какие свойства они изменяют — в [Методы](Методы.md). Примеры их использования и вывода — в [Примеры использования.md](Примеры%20использования.md).

## Требования

- JDK 21, внешних зависимостей нет
- Сервер ККМ 4.0 (порт по умолчанию `4398`)
- `Token` — только если на сервере выключен анонимный доступ

## Использование

Один экземпляр `SkkmConnector` — одна рабочая сессия.

1. Задайте подключение: адрес, токен, имя кассы, кассира.
2. Перед новым чеком вызовите `NewCheck` — очистятся позиции, оплаты, покупатель и коррекция. Кассир, `PaymentType` и `TaxVariant` не сбрасываются.
3. Заполните свойства под операцию.
4. Вызовите метод.
5. При ошибке читайте `ErrorCode` и `ErrorDescription`.

```java
if (!connector.PrintCheck().join())
    throw new IllegalStateException(connector.ErrorCode + ": " + connector.ErrorDescription);
```

Ограничения:

- коннектор не проверяет состав чека;
- после `Dispose()` (или `close()` в try-with-resources) экземпляр использовать нельзя.

Методы запросов возвращают `CompletableFuture<Boolean>`: дождаться ответа – `join()`, без ожидания – `thenAccept(...)`.

### Параметры подключения

| Свойство     | Тип    | Обязательный | По умолчанию     | Назначение                                                                                                     |
| ------------ | ------ | ------------ | ---------------- | -------------------------------------------------------------------------------------------------------------- |
| Address      | string | +            | localhost:4398   | Адрес сервера ККМ (`хост` или `хост:порт`). Порт можно опустить — тогда 4398.                                  |
| Token        | string | -            |                  | Токен авторизации (`api_key`). <br>Если включен анонимный доступ к REST API, то указывать токен необязательно. |
| DeviceName   | string | +            |                  | Имя устройства на сервере                                                                                      |
| CashierName  | string | -            |                  | ФИО кассира                                                                                                    |
| CashierVatin | string | -            |                  | ИНН кассира                                                                                                    |
| TerminalId   | string | -            |                  | Идентификатор рабочего места (`terminalId`)                                                                    |

### Примеры

#### Получение подробной информации о ККТ

```java
import java.math.BigDecimal;
import rbsoftskkm.core.SkkmConnector;
import rbsoftskkm.dto.enums.*;

var connector = new SkkmConnector();
connector.Address = "localhost";
connector.DeviceName = "Emulator";
connector.Token = "a6261fa7-6675-41c6-a9f5-cee920e1d71c";

if (connector.GetKktInfo().join())
    System.out.println("ФФД: " + connector.DeviceFfdVersion + ", строка: " + connector.DeviceLineLength);
else
    System.out.println("" + connector.ErrorCode + ": " + connector.ErrorDescription);
```

#### Открытие смены

```java
import java.math.BigDecimal;
import rbsoftskkm.core.SkkmConnector;
import rbsoftskkm.dto.enums.*;

var connector = new SkkmConnector();
connector.Address = "localhost";
connector.DeviceName = "Emulator";
connector.CashierName = "Иванов И.В.";
connector.CashierVatin = "520205004556";

if (connector.OpenShift().join())
    System.out.println("Смена открыта: " + connector.ShiftNumber);
else
    System.out.println("" + connector.ErrorCode + ": " + connector.ErrorDescription);
```

#### Чек прихода

```java
import java.math.BigDecimal;
import rbsoftskkm.core.SkkmConnector;
import rbsoftskkm.dto.enums.*;

var connector = new SkkmConnector();
connector.Address = "localhost";
connector.DeviceName = "Emulator";
connector.CashierName = "Иванов И.В.";

connector.NewCheck(CheckType.Sale, TaxSystem.Osn);

connector.AddPosition(
    "Кофе",
    new BigDecimal("2"),
    new BigDecimal("50"),
    new BigDecimal("100"),
    TaxRate.Vat22,
    SignCalculationObject.Goods,
    SignMethodCalculation.FullPayment,
    MeasureOfQuantity.Piece);

connector.Cash = new BigDecimal("100");

if (connector.PrintCheck().join())
    System.out.println("ФП: " + connector.FiscalSign + ", смена: " + connector.ShiftNumber + ", DocId: " + connector.getDocId());
else
    System.out.println("" + connector.ErrorCode + ": " + connector.ErrorDescription);
```

## Установка

Пакеты: `rbsoftskkm.core` (класс `SkkmConnector`), `rbsoftskkm.dto.enums`, `rbsoftskkm.dto.positions`, `rbsoftskkm.dto.results`.

Структура:

```
src/main/java/rbsoftskkm/
├── core/            – SkkmConnector и его части: Api, Input, Output, Request, Response, Transport
└── dto/
    ├── enums/       – перечисления
    ├── positions/   – Position, PositionTable
    └── results/     – CodeMarkInfo, Counter, DeviceListResponse, KktLicense, ReportFieldDescriptions, ReportValue
```


### Собрать jar

Из корня репозитория:

```powershell
mvn package
```

В `target/` появится `RBSoftSkkm-<версия>.jar`. Версию задает `version` в `pom.xml`. Тесты – `mvn test`.

### Подключить к своему проекту

Установить в локальный репозиторий Maven:

```powershell
mvn install
```

и добавить зависимость:

```xml
<dependency>
    <groupId>ru.rbsoft</groupId>
    <artifactId>RBSoftSkkm</artifactId>
    <version>1.34.42</version>
</dependency>
```

Либо подключить собранный jar напрямую (в IntelliJ IDEA: File -> Project Structure -> Libraries).

## Лицензия

Распространяется свободно по лицензии **MIT** — см. [LICENSE.md](LICENSE.md).

**Разработчик:** Жамбалов Батор / RBSoft · [rbsoft.ru](https://rbsoft.ru) ·
[online@rbsoft.ru](mailto:online@rbsoft.ru)
