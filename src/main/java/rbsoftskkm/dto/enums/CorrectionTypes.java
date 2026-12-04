package rbsoftskkm.dto.enums;

/**
 * Тип коррекции:
 * <p>
 * OnOwn - Самостоятельно
 * </p>
 * <p>
 * AsPrescribed - По предписанию налогового органа
 * </p>
 */
public enum CorrectionTypes {

    /** Самостоятельно */
    OnOwn(0),

    /** По предписанию налогового органа. Рекомендуется заполнять номер предписания. */
    AsPrescribed(1);

    private final int value;

    CorrectionTypes(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static CorrectionTypes fromValue(int value) {
        for (CorrectionTypes item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
