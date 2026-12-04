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
import Core.SkkmConnector;
import Dto.Enums.*;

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
import Core.SkkmConnector;
import Dto.Enums.*;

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
import Core.SkkmConnector;
import Dto.Enums.*;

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

Пакеты: `Core` (класс `SkkmConnector`), `Dto.Enums`, `Dto.Positions`, `Dto.Results`.

В демо-приложении всегда лежит последняя версия коннектора. Сборка и подключение пакета ниже — для тех, кто внёс свою доработку в коннектор и подключает её к своему проекту.

Подключайте локальный `.jar` из папки `jar/` или ссылку на проект.

### Собрать пакет

Из корня репозитория:

```powershell
mvn install
```

В `jar/` появится файл вида `SkkmConnector-1.34.42.jar`, а сам пакет попадёт в локальный репозиторий Maven (`~/.m2`). Версию задаёт `version` в `SkkmConnector/pom.xml`.

### Подключить пакет

После `mvn install` в `pom.xml` вашего приложения достаточно:

```xml
<dependency>
    <groupId>ru.rbsoft</groupId>
    <artifactId>SkkmConnector</artifactId>
    <version>1.34.42</version>
</dependency>
```

Либо подключить jar из `jar/` напрямую (в IntelliJ IDEA: File -> Project Structure -> Libraries).

### Ссылка на проект

Когда коннектор лежит рядом и пакет собирать не нужно, добавьте модуль в корневой `pom.xml` своего проекта:

```xml
<modules>
    <module>../SKKMConnectorJava/SkkmConnector</module>
</modules>
```

## Лицензия

Распространяется свободно по лицензии **MIT** — см. [LICENSE](LICENSE).

**Разработчик:** Жамбалов Батор / RBSoft · [rbsoft.ru](https://rbsoft.ru) ·
[online@rbsoft.ru](mailto:online@rbsoft.ru)
