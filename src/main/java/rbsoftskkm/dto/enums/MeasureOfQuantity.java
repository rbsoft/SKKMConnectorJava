package rbsoftskkm.dto.enums;

/**
 * Мера количества предмета расчёта (таблица 114 ФФД):
 * <p>
 * Piece - Штука или единица (поштучная реализация)
 * </p>
 * <p>
 * Gram - Грамм
 * </p>
 * <p>
 * Kilogram - Килограмм
 * </p>
 * <p>
 * Tonne - Тонна
 * </p>
 * <p>
 * Centimeter - Сантиметр
 * </p>
 * <p>
 * Decimeter - Дециметр
 * </p>
 * <p>
 * Meter - Метр
 * </p>
 * <p>
 * SquareCentimeter - Квадратный сантиметр
 * </p>
 * <p>
 * SquareDecimeter - Квадратный дециметр
 * </p>
 * <p>
 * SquareMeter - Квадратный метр
 * </p>
 * <p>
 * Milliliter - Миллилитр
 * </p>
 * <p>
 * Liter - Литр
 * </p>
 * <p>
 * CubicMeter - Кубический метр
 * </p>
 * <p>
 * KilowattHour - Киловатт-час
 * </p>
 * <p>
 * Gigacalorie - Гигакалория
 * </p>
 * <p>
 * Day - Сутки
 * </p>
 * <p>
 * Hour - Час
 * </p>
 * <p>
 * Minute - Минута
 * </p>
 * <p>
 * Second - Секунда
 * </p>
 * <p>
 * Kilobyte - Килобайт
 * </p>
 * <p>
 * Megabyte - Мегабайт
 * </p>
 * <p>
 * Gigabyte - Гигабайт
 * </p>
 * <p>
 * Terabyte - Терабайт
 * </p>
 * <p>
 * Other - Иная единица измерения
 * </p>
 */
public enum MeasureOfQuantity {

    /** Штука или единица (поштучная реализация). */
    Piece(0),

    /** Грамм. */
    Gram(10),

    /** Килограмм. */
    Kilogram(11),

    /** Тонна. */
    Tonne(12),

    /** Сантиметр. */
    Centimeter(20),

    /** Дециметр. */
    Decimeter(21),

    /** Метр. */
    Meter(22),

    /** Квадратный сантиметр. */
    SquareCentimeter(30),

    /** Квадратный дециметр. */
    SquareDecimeter(31),

    /** Квадратный метр. */
    SquareMeter(32),

    /** Миллилитр. */
    Milliliter(40),

    /** Литр. */
    Liter(41),

    /** Кубический метр. */
    CubicMeter(42),

    /** Киловатт-час. */
    KilowattHour(50),

    /** Гигакалория. */
    Gigacalorie(51),

    /** Сутки. */
    Day(70),

    /** Час. */
    Hour(71),

    /** Минута. */
    Minute(72),

    /** Секунда. */
    Second(73),

    /** Килобайт. */
    Kilobyte(80),

    /** Мегабайт. */
    Megabyte(81),

    /** Гигабайт. */
    Gigabyte(82),

    /** Терабайт. */
    Terabyte(83),

    /** Иная единица измерения. */
    Other(255);

    private final int value;

    MeasureOfQuantity(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static MeasureOfQuantity fromValue(int value) {
        for (MeasureOfQuantity item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
