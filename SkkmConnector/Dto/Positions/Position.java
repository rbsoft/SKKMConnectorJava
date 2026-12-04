package Dto.Positions;

import java.math.BigDecimal;
import java.util.ArrayList;
import Core.SkkmConnector;
import Dto.Enums.*;

/**
 * Строка документа — одна строка таблицы {@link SkkmConnector#Positions}.
 * Вид строки определяется заполненными колонками:
 * <p>
 * FiscalString = true — фискальная строка (товар, услуга), её добавляет {@link SkkmConnector#AddPosition};
 * </p>
 * <p>
 * PictureValue — картинка;
 * </p>
 * <p>
 * BarcodeValue — штрихкод;
 * </p>
 * <p>
 * lineStyle — разделительная линия;
 * </p>
 * <p>
 * иначе — текст (Text), его добавляет {@link SkkmConnector#AddText}.
 * </p>
 */
public final class Position {
    /** Таблица строк документа {@link SkkmConnector#Positions}. */
    public static final class PositionTable extends ArrayList<Position> {
        /** Добавляет пустую строку и возвращает её — так добавляются штрихкод, картинка и разделительная линия. */
        public Position Add() {
            var row = new Position();
            add(row);
            return row;
        }
    }

    // ── Фискальная строка

    /** Признак фискальной строки (товар, услуга). */
    public boolean FiscalString;

    /** Наименование товара или услуги. */
    public String Name = "";

    /** Количество. */
    public BigDecimal Quantity = BigDecimal.ONE;

    /** Цена единицы с учётом скидок и наценок. */
    public BigDecimal PriceWithDiscount = BigDecimal.ZERO;

    /** Сумма позиции с учётом скидок и наценок. */
    public BigDecimal SumWithDiscount = BigDecimal.ZERO;

    /** Ставка НДС. */
    public TaxRate Tax = TaxRate.None;

    /** Признак предмета расчёта. */
    public SignCalculationObject SignCalculationObject;

    /** Признак способа расчёта. */
    public SignMethodCalculation SignMethodCalculation;

    /** Мера количества предмета расчёта (ФФД 1.2). */
    public MeasureOfQuantity MeasureOfQuantity;

    /** Единица измерения предмета расчёта. */
    public String MeasurementUnit;

    /** Дополнительный реквизит предмета расчёта. */
    public String AdditionalAttribute;

    /** Код маркировки (КИЗ) как есть. Передаётся в данных кода товара (GoodCodeData.Barcode). */
    public String Cis;

    /** Считанный штрихкод маркировки в Base64. Передаётся в данных кода товара (GoodCodeData.MarkingCode). */
    public String Cis_Base64;

    /** Тип товара. */
    public String CommodityGroup;

    /** Код страны происхождения. */
    public String CountryOfOrigin;

    /** Номер таможенной декларации. */
    public String CustomsDeclaration;

    /** Отдел (секция). */
    public int Department;

    /** Сумма скидки. */
    public BigDecimal DiscountSum = BigDecimal.ZERO;

    /** Сумма акциза. */
    public BigDecimal ExciseAmount;

    /** Дробное количество маркированного товара: знаменатель. */
    public int FractionalQuantityDenominator;

    /** Дробное количество маркированного товара: числитель. */
    public int FractionalQuantityNumerator;

    /** GTIN (код товара). */
    public String GTIN;

    /** Серийный номер товара. */
    public String SerialNumber;

    /** Тип маркировки: «02» — мех, «05» — табак, «1520» — обувь. */
    public String StampType;

    /** Отраслевой реквизит: идентификатор проверки кода маркировки (для онлайн-проверки — параметры UUID и Time). */
    public String IndustryAttributeAttributeValue;

    /** Отраслевой реквизит: дата документа-основания в формате «DD.MM.YYYY». */
    public String IndustryAttributeDocumentDate;

    /** Отраслевой реквизит: номер документа-основания. */
    public String IndustryAttributeDocumentNumber;

    /** Отраслевой реквизит: идентификатор ФОИВ (тег 1262). */
    public String IndustryAttributeIdentifierFoiv;

    /** Признак агента по предмету расчёта. */
    public AgentType SignSubjectCalculationAgent;

    /** Операция платёжного агента. */
    public String PayingAgentOperation;

    /** Телефоны платёжного агента. */
    public String[] PayingAgentPhone;

    /** Телефоны оператора по приёму платежей (тег 1074). */
    public String[] ReceivePaymentsOperatorPhone;

    /** Адрес оператора перевода (тег 1005). */
    public String MoneyTransferOperatorAddress;

    /** Наименование оператора перевода (тег 1026). */
    public String MoneyTransferOperatorName;

    /** Телефоны оператора перевода (тег 1075). */
    public String[] MoneyTransferOperatorPhone;

    /** ИНН оператора перевода (тег 1016). */
    public String MoneyTransferOperatorVATIN;

    /** Наименование поставщика. */
    public String VendorDataName;

    /** Телефоны поставщика. */
    public String[] VendorDataPhones;

    /** ИНН поставщика. */
    public String VendorDataVatin;

    /** Сумма НДС. */
    public BigDecimal TaxSum = BigDecimal.ZERO;

    // ── Текст

    /**
     * Текст. Для текстовой строки — сама строка (поддерживаются префиксы [big], [bold], [center], [QR], [line] и др.);
     * для фискальной строки — текст, который печатается после неё.
     */
    public String Text;

    /** Шрифт текстовой строки. */
    public PrintFont Font;

    /** Выравнивание текстовой строки. */
    public PrintAlignment Alignment;

    /** Шрифт текста, который печатается после фискальной строки. */
    public PrintFont TextFont;

    /** Выравнивание текста, который печатается после фискальной строки. */
    public PrintAlignment TextAlignment;

    // ── Разделительная линия

    /** Стиль разделительной строки. Если задан, строка печатается как разделительная линия. */
    public LineStyle lineStyle;

    // ── Штрихкод

    /** Тип штрихкода. */
    public BarcodeType BarcodeType = Dto.Enums.BarcodeType.QR;

    /** Значение штрихкода в текстовом виде или в Base64 (Base64 коннектор определяет сам). */
    public String BarcodeValue;

    /** Выравнивание штрихкода. */
    public PrintAlignment BarcodeAlignment = PrintAlignment.Center;

    // ── Картинка

    /** Картинка в Base64 (BMP или PNG). */
    public String PictureValue;

    /** Выравнивание картинки. */
    public PictureAlignment PictureAlignment = Dto.Enums.PictureAlignment.Center;
}
