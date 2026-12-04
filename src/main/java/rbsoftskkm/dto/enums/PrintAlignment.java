package rbsoftskkm.dto.enums;

/**
 * Выравнивание строки или штрихкода при печати:
 * <p>
 * Left - По левому краю
 * </p>
 * <p>
 * Center - По центру
 * </p>
 * <p>
 * Right - По правому краю
 * </p>
 * <p>
 * Width - На всю ширину
 * </p>
 */
public enum PrintAlignment {

    /** По левому краю. */
    Left(0),

    /** По центру. */
    Center(1),

    /** По правому краю. */
    Right(2),

    /** На всю ширину. */
    Width(3);

    private final int value;

    PrintAlignment(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static PrintAlignment fromValue(int value) {
        for (PrintAlignment item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
