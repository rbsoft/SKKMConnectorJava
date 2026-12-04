package rbsoftskkm.dto.enums;

/**
 * Статус локального модуля:
 * <p>Unknown — неизвестно</p>
 * <p>Ready — готов</p>
 * <p>Initialization — инициализация</p>
 * <p>Failure — ошибка</p>
 * <p>NotConfigured — не настроен</p>
 */
public enum LocalModuleStatus {

    /** Неизвестно. */
    Unknown(0),

    /** Готов. */
    Ready(1),

    /** Инициализация. */
    Initialization(2),

    /** Ошибка. */
    Failure(3),

    /** Не настроен. */
    NotConfigured(4);

    private final int value;

    LocalModuleStatus(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static LocalModuleStatus fromValue(int value) {
        for (LocalModuleStatus item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
