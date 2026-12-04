package rbsoftskkm.dto.enums;

/**
 * Тип штрихкода для печати в документе.
 * <p>
 * QR - QR-код
 * </p>
 * <p>
 * EAN13 - EAN-13
 * </p>
 * <p>
 * EAN8 - EAN-8
 * </p>
 * <p>
 * EAN13 - EAN-13
 * </p>
 * <p>
 * CODE39 - Code 39
 * </p>
 * <p>
 * CODE93 - Code 93
 * </p>
 * <p>
 * CODE128 - Code 128
 * </p>
 * <p>
 * UPCA - UPC-A
 * </p>
 * <p>
 * UPCE - UPC-E
 * </p>
 * <p>
 * ITF - Interleaved 2 of 5
 * </p>
 * <p>
 * CODABAR - Codabar
 * </p>
 * <p>
 * PDF417 - PDF417
 * </p>
 * <p>
 * CODE32 - Code 32
 * </p>
 */
public enum BarcodeType {

    /** QR-код */
    QR(0),

    /** EAN-13 */
    EAN13(1),

    /** EAN-8 */
    EAN8(2),

    /** Code 39 */
    CODE39(3),

    /** Code 93 */
    CODE93(4),

    /** Code 128 */
    CODE128(5),

    /** UPC-A */
    UPCA(6),

    /** UPC-E */
    UPCE(7),

    /** Interleaved 2 of 5 */
    ITF(8),

    /** Codabar */
    CODABAR(9),

    /** PDF417 */
    PDF417(10),

    /** Code 32 */
    CODE32(11);

    private final int value;

    BarcodeType(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static BarcodeType fromValue(int value) {
        for (BarcodeType item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
