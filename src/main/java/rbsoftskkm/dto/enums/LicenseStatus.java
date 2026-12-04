package rbsoftskkm.dto.enums;

/**
 * Статус лицензии Сервера ККМ:
 * <p>
 * None — проверка ещё не проводилась
 * </p>
 * <p>
 * Ok — лицензия присутствует
 * </p>
 * <p>
 * Fail — лицензия отсутствует
 * </p>
 * <p>
 * Blocked — лицензия заблокирована
 * </p>
 */
public enum LicenseStatus {

    /** Проверка ещё не проводилась. */
    None(0),

    /** Лицензия присутствует. */
    Ok(1),

    /** Лицензия отсутствует. */
    Fail(2),

    /** Лицензия заблокирована. */
    Blocked(3);

    private final int value;

    LicenseStatus(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static LicenseStatus fromValue(int value) {
        for (LicenseStatus item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
