package rbsoftskkm.dto.enums;

/**
 * Стиль разделительной линии:
 * <p>
 * Solid - Сплошная линия (по умолчанию)
 * </p>
 * <p>
 * Bold - Жирная линия
 * </p>
 * <p>
 * Dashed - Штриховая линия
 * </p>
 * <p>
 * Dotted - Пунктирная линия
 * </p>
 * <p>
 * Double - Двойная линия
 * </p>
 */
public enum LineStyle {

    /** Сплошная линия (по умолчанию). */
    Solid(0),

    /** Жирная линия. */
    Bold(1),

    /** Штриховая линия. */
    Dashed(2),

    /** Пунктирная линия. */
    Dotted(3),

    /** Двойная линия. */
    Double(4);

    private final int value;

    LineStyle(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static LineStyle fromValue(int value) {
        for (LineStyle item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
