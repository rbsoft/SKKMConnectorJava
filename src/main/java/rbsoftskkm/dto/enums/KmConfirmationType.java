package rbsoftskkm.dto.enums;

/**
 * Признак подтверждения кода маркировки при закрытии сессии регистрации:
 * <p>
 * Included - Код маркировки включён в документ реализации
 * </p>
 * <p>
 * NotIncluded - Код маркировки не включён в документ реализации
 * </p>
 */
public enum KmConfirmationType {

    /** Код маркировки включён в документ реализации. */
    Included(0),

    /** Код маркировки не включён в документ реализации. */
    NotIncluded(1);

    private final int value;

    KmConfirmationType(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static KmConfirmationType fromValue(int value) {
        for (KmConfirmationType item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
