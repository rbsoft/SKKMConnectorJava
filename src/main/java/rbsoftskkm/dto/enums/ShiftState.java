package rbsoftskkm.dto.enums;

/**
 * Состояние кассовой смены:
 * <p>
 * Closed - Смена закрыта
 * </p>
 * <p>
 * Opened - Смена открыта
 * </p>
 * <p>
 * Expired - Смена истекла (открыта более 24 часов)
 * </p>
 */
public enum ShiftState {

    /** Смена закрыта */
    Closed(1),

    /** Смена открыта */
    Opened(2),

    /** Смена истекла (открыта более 24 часов) */
    Expired(3);

    private final int value;

    ShiftState(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static ShiftState fromValue(int value) {
        for (ShiftState item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
