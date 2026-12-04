package rbsoftskkm.dto.enums;

/**
 * Часовая зона места расчёта (тег 1011 ФФД):
 * <p>
 * Auto - Авто (из настроек ККТ)
 * </p>
 * <p>
 * MskMinus1 - 1-я часовая зона (МСК−1, UTC+2)
 * </p>
 * <p>
 * Msk - 2-я часовая зона (МСК, UTC+3)
 * </p>
 * <p>
 * MskPlus1 - 3-я часовая зона (МСК+1, UTC+4)
 * </p>
 * <p>
 * MskPlus2 - 4-я часовая зона (МСК+2, UTC+5)
 * </p>
 * <p>
 * MskPlus3 - 5-я часовая зона (МСК+3, UTC+6)
 * </p>
 * <p>
 * MskPlus4 - 6-я часовая зона (МСК+4, UTC+7)
 * </p>
 * <p>
 * MskPlus5 - 7-я часовая зона (МСК+5, UTC+8).
 * </p>
 * <p>
 * MskPlus6 - 8-я часовая зона (МСК+6, UTC+9)
 * </p>
 * <p>
 * MskPlus7 -  9-я часовая зона (МСК+7, UTC+10)
 * </p>
 * <p>
 * MskPlus8 - 10-я часовая зона (МСК+8, UTC+11)
 * </p>
 * <p>
 * MskPlus9 - 11-я часовая зона (МСК+9, UTC+12)
 * </p>
 */
public enum CheckTimeZone {

    /** Авто (из настроек ККТ). */
    Auto(0),

    /** 1-я часовая зона (МСК−1, UTC+2). */
    MskMinus1(1),

    /** 2-я часовая зона (МСК, UTC+3). */
    Msk(2),

    /** 3-я часовая зона (МСК+1, UTC+4). */
    MskPlus1(3),

    /** 4-я часовая зона (МСК+2, UTC+5). */
    MskPlus2(4),

    /** 5-я часовая зона (МСК+3, UTC+6). */
    MskPlus3(5),

    /** 6-я часовая зона (МСК+4, UTC+7). */
    MskPlus4(6),

    /** 7-я часовая зона (МСК+5, UTC+8). */
    MskPlus5(7),

    /** 8-я часовая зона (МСК+6, UTC+9). */
    MskPlus6(8),

    /** 9-я часовая зона (МСК+7, UTC+10). */
    MskPlus7(9),

    /** 10-я часовая зона (МСК+8, UTC+11). */
    MskPlus8(10),

    /** 11-я часовая зона (МСК+9, UTC+12). */
    MskPlus9(11);

    private final int value;

    CheckTimeZone(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static CheckTimeZone fromValue(int value) {
        for (CheckTimeZone item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
