package rbsoftskkm.dto.enums;

/** Класс (тип) устройства. */
public enum DeviceClass {

    /** Принтер. Зарезервировано. */
    Printer(1),

    /** Чековый принтер. Зарезервировано. */
    CheckPrinter(2),

    /** Фискальный регистратор (не онлайн-ККМ). Зарезервировано. */
    Fr(3),

    /** Онлайн-ККМ, применяемая в РФ в соответствии с ФЗ-54. */
    Kkt(4),

    /** Эквайринговый терминал. Зарезервировано. */
    Acquiring(5),

    /** Терминал сбора данных. Зарезервировано. */
    Tsd(6),

    /** Электронные весы. Зарезервировано. */
    Weigher(7),

    /** Электронные весы с печатью этикеток. Зарезервировано. */
    LabelWeigher(8),

    /** Сканер штрихкодов. Зарезервировано. */
    BarcodeScanner(9);

    private final int value;

    DeviceClass(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static DeviceClass fromValue(int value) {
        for (DeviceClass item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
