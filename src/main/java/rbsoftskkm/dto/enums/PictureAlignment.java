package rbsoftskkm.dto.enums;

/**
 * Выравнивание изображения при печати или загрузке в ККТ:
 * <p>
 * Left - По левому краю
 * </p>
 * <p>
 * Center - По центру
 * </p>
 * <p>
 * Right - По правому краю
 * </p>
 */
public enum PictureAlignment {

    /** По левому краю. */
    Left(1),

    /** По центру. */
    Center(2),

    /** По правому краю. */
    Right(3);

    private final int value;

    PictureAlignment(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static PictureAlignment fromValue(int value) {
        for (PictureAlignment item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
