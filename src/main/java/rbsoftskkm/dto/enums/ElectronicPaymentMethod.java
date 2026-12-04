package rbsoftskkm.dto.enums;

/**
 * Признак способа оплаты безналичными:
 * <p>
 * FullPrepayment - Предоплата 100%
 * </p>
 * <p>
 * PartialPrepayment - Предоплата
 * </p>
 * <p>
 * Advance - Аванс
 * </p>
 * <p>
 * FullPayment - Полный расчёт
 * </p>
 * <p>
 * PartialPaymentAndCredit - Частичный расчёт и кредит
 * </p>
 * <p>
 * CreditTransfer - Передача в кредит
 * </p>
 * <p>
 * CreditPayment - Оплата кредита
 * </p>
 */
public enum ElectronicPaymentMethod {

    /** Предоплата 100%. */
    FullPrepayment(0),

    /** Предоплата. */
    PartialPrepayment(1),

    /** Аванс. */
    Advance(2),

    /** Полный расчёт. */
    FullPayment(3),

    /** Частичный расчёт и кредит. */
    PartialPaymentAndCredit(4),

    /** Передача в кредит. */
    CreditTransfer(5),

    /** Оплата кредита. */
    CreditPayment(6);

    private final int value;

    ElectronicPaymentMethod(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static ElectronicPaymentMethod fromValue(int value) {
        for (ElectronicPaymentMethod item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
