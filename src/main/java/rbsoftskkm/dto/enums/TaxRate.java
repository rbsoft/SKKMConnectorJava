package rbsoftskkm.dto.enums;

/**
 * Ставка НДС:
 * none — Без НДС;
 * Vat0 — НДС 0%;
 * Vat5 — НДС 5%;
 * Vat7 — НДС 7%;
 * Vat10 — НДС 10%;
 * Vat18 — НДС 18%;
 * Vat20 — НДС 20%;
 * Vat22 — НДС 22%
 * Расчётные ставки:
 * Vat5_105 — 5/105%;
 * Vat7_107 — 7/107%;
 * Vat10_110 — 10/110%;
 * Vat18_118 — 18/118%;
 * Vat20_120 — 20/120%;
 * Vat22_122 — 22/122%
 */
public enum TaxRate {

    /** Без НДС. */
    None(0),

    /** НДС 0%. */
    Vat0(1),

    /** НДС 5%. */
    Vat5(2),

    /** НДС 7%. */
    Vat7(3),

    /** НДС 10%. */
    Vat10(4),

    /** НДС 18%. */
    Vat18(5),

    /** НДС 20%. */
    Vat20(6),

    /** НДС 22%. */
    Vat22(7),

    /** Расчётная ставка НДС 5/105. */
    Vat5_105(8),

    /** Расчётная ставка НДС 7/107. */
    Vat7_107(9),

    /** Расчётная ставка НДС 10/110. */
    Vat10_110(10),

    /** Расчётная ставка НДС 18/118. */
    Vat18_118(11),

    /** Расчётная ставка НДС 20/120. */
    Vat20_120(12),

    /** Расчётная ставка НДС 22/122. */
    Vat22_122(13);

    private final int value;

    TaxRate(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static TaxRate fromValue(int value) {
        for (TaxRate item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
