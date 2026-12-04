package rbsoftskkm.dto.enums;

/**
 * Система налогообложения:
 * <p>
 * ОСН - Общий
 * </p>
 * <p>
 * УСН - Упрощенная Доход
 * </p>
 * <p>
 * УСНД_Р - Упрощенная Доход минус Расход
 * </p>
 * <p>
 * ЕНВД - Единый налог на вмененный доход
 * </p>
 * <p>
 * ЕСН - Единый сельскохозяйственный налог
 * </p>
 * <p>
 * ПСН - Патентная система налогообложения
 * </p>
 */
public enum TaxSystem {

    /** Общий */
    Osn(0),

    /** Упрощенная Доход */
    Usn(1),

    /** Упрощенная Доход минус Расход */
    UsnDr(2),

    /** Единый налог на вмененный доход */
    Envd(3),

    /** Единый сельскохозяйственный налог */
    Esn(4),

    /** Патентная система налогообложения */
    Psn(5);

    private final int value;

    TaxSystem(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static TaxSystem fromValue(int value) {
        for (TaxSystem item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
