package rbsoftskkm.dto.enums;

/**
 * Признак агента (тег 1222 ФФД):
 * <p>
 * BankPaymentAgent - Банковский платежный агент
 * </p>
 * <p>
 * BankPaymentSubagent - Банковский платежный субагент
 * </p>
 * <p>
 * PaymentAgent - Платежный агент
 * </p>
 * <p>
 * PaymentSubagent - Платёжный субагент
 * </p>
 * <p>
 * Attorney - Поверенный
 * </p>
 * <p>
 * Commissioner - Комиссионер
 * </p>
 * <p>
 * Agent - Агент (иной тип).
 * </p>
 */
public enum AgentType {

    /** Банковский платёжный агент. */
    BankPaymentAgent(0),

    /** Банковский платёжный субагент. */
    BankPaymentSubagent(1),

    /** Платёжный агент. */
    PaymentAgent(2),

    /** Платёжный субагент. */
    PaymentSubagent(3),

    /** Поверенный. */
    Attorney(4),

    /** Комиссионер. */
    Commissioner(5),

    /** Агент (иной тип). */
    Agent(6);

    private final int value;

    AgentType(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static AgentType fromValue(int value) {
        for (AgentType item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
