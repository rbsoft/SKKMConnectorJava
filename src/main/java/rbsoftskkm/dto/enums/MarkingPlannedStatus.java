package rbsoftskkm.dto.enums;

/**
 * Планируемый статус товара при проверке кода маркировки (таблица 105 ФФД):
 * <p>
 * NotSpecified - Не задан (значение по умолчанию в запросе)
 * </p>
 * <p>
 * Sold - Реализован
 * </p>
 * <p>
 * InSale - Мерный товар в стадии реализации
 * </p>
 * <p>
 * Returned - Возвращён
 * </p>
 * <p>
 * PartiallyReturned - Часть товара возвращена
 * </p>
 * <p>
 * PieceInSale - Штучный товар в стадии реализации
 * </p>
 * <p>
 * MeasuredSold - Мерный товар реализован
 * </p>
 * <p>
 * Unchanged - Статус не изменился
 * </p>
 */
public enum MarkingPlannedStatus {

    /** Не задан (значение по умолчанию в запросе). */
    NotSpecified(0),

    /** Реализован. */
    Sold(1),

    /** Мерный товар в стадии реализации. */
    InSale(2),

    /** Возвращён. */
    Returned(3),

    /** Часть товара возвращена. */
    PartiallyReturned(4),

    /** Штучный товар в стадии реализации. */
    PieceInSale(5),

    /** Мерный товар реализован. */
    MeasuredSold(6),

    /** Статус не изменился. */
    Unchanged(255);

    private final int value;

    MarkingPlannedStatus(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static MarkingPlannedStatus fromValue(int value) {
        for (MarkingPlannedStatus item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
