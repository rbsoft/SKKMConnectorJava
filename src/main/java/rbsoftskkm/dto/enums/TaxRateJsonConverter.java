package rbsoftskkm.dto.enums;

/**
 * Сериализует {@link TaxRate} в строку ставки НДС, которую ждёт сервер ККМ
 * (none, 0, 5, 7, 10, 18, 20, 22, 5/105, 7/107, 10/110, 18/118, 20/120, 22/122).
 */
public final class TaxRateJsonConverter {
    private static final Object[][] Rates =
    {
        { TaxRate.None, "none" },
        { TaxRate.Vat0, "0" },
        { TaxRate.Vat5, "5" },
        { TaxRate.Vat7, "7" },
        { TaxRate.Vat10, "10" },
        { TaxRate.Vat18, "18" },
        { TaxRate.Vat20, "20" },
        { TaxRate.Vat22, "22" },
        { TaxRate.Vat5_105, "5/105" },
        { TaxRate.Vat7_107, "7/107" },
        { TaxRate.Vat10_110, "10/110" },
        { TaxRate.Vat18_118, "18/118" },
        { TaxRate.Vat20_120, "20/120" },
        { TaxRate.Vat22_122, "22/122" },
    };

    /** Неизвестная строка — без НДС. */
    public TaxRate Read(String text) {
        for (Object[] rate : Rates)
            if (rate[1].equals(text))
                return (TaxRate) rate[0];
        return TaxRate.None;
    }

    /** Неизвестная ставка — "none". */
    public String Write(TaxRate value) {
        for (Object[] rate : Rates)
            if (rate[0] == value)
                return (String) rate[1];
        return "none";
    }
}
