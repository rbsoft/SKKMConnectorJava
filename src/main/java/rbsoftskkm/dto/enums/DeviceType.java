package rbsoftskkm.dto.enums;

/**
 * Тип драйвера устройства:
 * <p>
 * Shtrih - Shtrih
 * </p>
 * <p>
 * Native1C - 1С(4.7)
 * </p>
 * <p>
 * AtolFRv10 - Atol
 * </p>
 * <p>
 * RrElectro - RrElectro
 * </p>
 * <p>
 * Native1C5000 - 1С(5.0)
 * </p>
 * <p>
 * KktLab - ККТ-Лаб
 * </p>
 * <p>
 * TorgBalance - Торговый баланс
 * </p>
 * <p>
 * EmulatorFR - Эмулятор
 * </p>
 */
public enum DeviceType {

    /** Shtrih. */
    Shtrih(1),

    /** 1С(4.7). */
    Native1C(2),

    /** Atol. */
    AtolFRv10(3),

    /** RrElectro. */
    RrElectro(4),

    /** 1С(5.0). */
    Native1C5000(5),

    /** ККТ-Лаб. */
    KktLab(6),

    /** Торговый баланс. */
    TorgBalance(7),

    /** Эмулятор. */
    EmulatorFR(100);

    private final int value;

    DeviceType(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static DeviceType fromValue(int value) {
        for (DeviceType item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
