package rbsoftskkm.dto.enums;

/**
 * Тип чека:
 * <p>
 * Text - Текст
 * </p>
 * <p>
 * Sale - Продажа (приход)
 * </p>
 * <p>
 * SaleReturn - Возврат (возврат прихода)
 * </p>
 * <p>
 * Purchase - Покупка (расход)
 * </p>
 * <p>
 * PurchaseReturn - Возврат покупки (возврат расхода)
 * </p>
 * <p>
 * CorrectionSale - Чек коррекции прихода
 * </p>
 * <p>
 * CorrectionSaleReturn - Чек коррекции возврата прихода
 * </p>
 * <p>
 * CorrectionPurchase - Чек коррекции расхода
 * </p>
 * <p>
 * CorrectionPurchaseReturn - Чек коррекции возврата расхода
 * </p>
 * <p>
 * Slip - Слип, нефискальный документ
 * </p>
 * <p>
 * Fiscalization - Фискализация
 * </p>
 * <p>
 * OpenShift - Открытие смены
 * </p>
 * <p>
 * CloseShift - Z-отчёт
 * </p>
 * <p>
 * ReportX - X-отчёт
 * </p>
 * <p>
 * ReportSettlement - Отчёт о состоянии расчётов
 * </p>
 * <p>
 * CashOut - Выемка
 * </p>
 * <p>
 * CashIn - Внесение
 * </p>
 * <p>
 * OpenCashDrawer - Открытие денежного ящика
 * </p>
 * <p>
 * CopyFromFn - Копия из ФН
 * </p>
 * <p>
 * DocumentCopy - Дубликат документа
 * </p>
 */
public enum CheckType {

    /** Текст. */
    Text(0),

    /** Продажа (приход). */
    Sale(1),

    /** Возврат (возврат прихода). */
    SaleReturn(2),

    /** Покупка (расход). */
    Purchase(3),

    /** Возврат покупки (возврат расхода). */
    PurchaseReturn(4),

    /** Чек коррекции прихода. */
    CorrectionSale(5),

    /** Чек коррекции возврата прихода. */
    CorrectionSaleReturn(6),

    /** Чек коррекции расхода. */
    CorrectionPurchase(7),

    /** Чек коррекции возврата расхода. */
    CorrectionPurchaseReturn(8),

    /** Слип. */
    Slip(9),

    /** Фискализация. */
    Fiscalization(10),

    /** Открытие смены. */
    OpenShift(11),

    /** Z-отчёт. */
    CloseShift(12),

    /** X-отчёт. */
    ReportX(13),

    /** Отчёт о состоянии расчётов. */
    ReportSettlement(14),

    /** Выемка. */
    CashOut(20),

    /** Внесение. */
    CashIn(21),

    /** Открытие денежного ящика. */
    OpenCashDrawer(22),

    /** Копия из ФН. */
    CopyFromFn(23),

    /** Дубликат документа. */
    DocumentCopy(24);

    private final int value;

    CheckType(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static CheckType fromValue(int value) {
        for (CheckType item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
