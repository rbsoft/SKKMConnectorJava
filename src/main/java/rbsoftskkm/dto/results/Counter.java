package rbsoftskkm.dto.results;

import java.math.BigDecimal;

/** Строка таблицы счётчиков {@link SkkmConnector#Counter} — итоги по одному типу операции. */
public final class Counter {
    /** Тип операции: «Приход», «Возврат прихода», «Расход», «Возврат расхода». */
    public String Operation = "";

    /** Количество операций. */
    public int Count;

    /** Сумма операций. */
    public BigDecimal Sum = BigDecimal.ZERO;

    /** Количество коррекций этого типа операции. */
    public int SalesCorrectionCount;

    /** Сумма коррекций этого типа операции. */
    public BigDecimal SalesCorrectionSum = BigDecimal.ZERO;

    /** Сумма оплат наличными. */
    public BigDecimal Cash = BigDecimal.ZERO;

    /** Сумма оплат безналичными. */
    public BigDecimal Electronically = BigDecimal.ZERO;

    /** Сумма оплат авансом. */
    public BigDecimal Prepaid = BigDecimal.ZERO;

    /** Сумма оплат в кредит. */
    public BigDecimal Credit = BigDecimal.ZERO;

    /** Сумма оплат встречным предоставлением. */
    public BigDecimal Barter = BigDecimal.ZERO;

    /** Сумма предоставленных скидок. */
    public BigDecimal DiscountSum = BigDecimal.ZERO;

    /** Количество предоставленных скидок. */
    public int DiscountCount;

    /** Сумма надбавок. */
    public BigDecimal AddingSum = BigDecimal.ZERO;

    /** Количество надбавок. */
    public int AddingCount;
}
