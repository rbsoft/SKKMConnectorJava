package rbsoftskkm.dto.enums;

/**
 * Признак способа расчёта (тег 1214 ФФД):
 * <p>
 * NotApplicable - Не применяется
 * </p>
 * <p>
 * FullPrepayment - Предоплата полная
 * </p>
 * <p>
 * PartialPrepayment - Предоплата частичная
 * </p>
 * <p>
 * Advance - Аванс
 * </p>
 * <p>
 * FullPayment - Полная оплата
 * </p>
 * <p>
 * PartialPaymentAndCredit - Частичная оплата и кредит
 * </p>
 * <p>
 * CreditTransfer - Передача в кредит
 * </p>
 * <p>
 * CreditPayment - Оплата кредита
 * </p>
 */
public enum SignMethodCalculation {

    /** Не применяется. */
    NotApplicable(0),

    /** Предоплата полная. */
    FullPrepayment(1),

    /** Предоплата частичная. */
    PartialPrepayment(2),

    /** Аванс. */
    Advance(3),

    /** Полная оплата. */
    FullPayment(4),

    /** Частичная оплата и кредит. */
    PartialPaymentAndCredit(5),

    /** Передача в кредит. */
    CreditTransfer(6),

    /** Оплата кредита. */
    CreditPayment(7);

    private final int value;

    SignMethodCalculation(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static SignMethodCalculation fromValue(int value) {
        for (SignMethodCalculation item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
