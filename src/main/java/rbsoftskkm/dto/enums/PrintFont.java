package rbsoftskkm.dto.enums;

/**
 * Шрифт текстовой строки документа:
 * <p>
 * Normal - Обычный
 * </p>
 * <p>
 * Bold - Жирный
 * </p>
 * <p>
 * Small - Мелкий
 * </p>
 * <p>
 * Medium - Средний
 * </p>
 * <p>
 * Big - Крупный
 * </p>
 * <p>
 * H1 - Заголовок 1
 * </p>
 * <p>
 * H2 - Заголовок 2
 * </p>
 * <p>
 * H3 - Заголовок 3
 * </p>
 * <p>
 * H4 - Заголовок 4
 * </p>
 * <p>
 * H5 - Заголовок 5
 * </p>
 */
public enum PrintFont {

    /** Обычный */
    Normal(0),

    /** Жирный */
    Bold(1),

    /** Мелкий */
    Small(2),

    /** Средний */
    Medium(3),

    /** Крупный */
    Big(4),

    /** Заголовок 1 */
    H1(5),

    /** Заголовок 2 */
    H2(6),

    /** Заголовок 3 */
    H3(7),

    /** Заголовок 4 */
    H4(8),

    /** Заголовок 5 */
    H5(9);

    private final int value;

    PrintFont(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static PrintFont fromValue(int value) {
        for (PrintFont item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
