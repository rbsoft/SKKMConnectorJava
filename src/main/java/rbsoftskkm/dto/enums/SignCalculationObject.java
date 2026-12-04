package rbsoftskkm.dto.enums;

/**
 * Признак предмета расчёта (тег 1212 ФФД):
 * <p>
 * NotApplicable - Не применяется
 * </p>
 * <p>
 * Goods - Товар (за исключением подакцизного)
 * </p>
 * <p>
 * ExcisableGoods - Подакцизный товар
 * </p>
 * <p>
 * Work - Работа
 * </p>
 * <p>
 * Service - Услуга
 * </p>
 * <p>
 * GamblingStake - Ставка (азартные игры)
 * </p>
 * <p>
 * GamblingPrize - Выигрыш (азартные игры)
 * </p>
 * <p>
 * LotteryTicket - Лотерейный билет или ставка
 * </p>
 * <p>
 * LotteryPrize - Выигрыш в лотерее
 * </p>
 * <p>
 * IntellectualProperty - Право на использование РИД или средств индивидуализации
 * </p>
 * <p>
 * Advance - Аванс, задаток, предоплата и аналогичные предметы расчёта
 * </p>
 * <p>
 * AgentFee - Агентское вознаграждение
 * </p>
 * <p>
 * Payout - Выплата (взнос, пени, штраф, вознаграждение, бонус и т.п.)
 * </p>
 * <p>
 * Other - Иной предмет расчёта
 * </p>
 * <p>
 * PropertyRight - Имущественное право
 * </p>
 * <p>
 * NonOperatingIncome - Внереализационный доход
 * </p>
 * <p>
 * OtherPayments - Иные платежи и взносы
 * </p>
 * <p>
 * TradeFee - Торговый сбор
 * </p>
 * <p>
 * TouristTax - Туристический налог
 * </p>
 * <p>
 * Deposit - Залог
 * </p>
 * <p>
 * Expense - Расход
 * </p>
 * <p>
 * PensionContributionIp - Взносы на ОПС ИП
 * </p>
 * <p>
 * PensionContribution - Взносы на ОПС
 * </p>
 * <p>
 * MedicalContributionIp - Взносы на ОМС ИП
 * </p>
 * <p>
 * MedicalContribution - Взносы на ОМС
 * </p>
 * <p>
 * SocialContribution - Взносы на ОСС
 * </p>
 * <p>
 * CasinoPayment - Платёж казино
 * </p>
 * <p>
 * CashWithdrawalByAgent - Выдача денежных средств банковским платёжным агентом
 * </p>
 * <p>
 * ExcisableMarkedWithoutCode - Подакцизный товар с маркировкой без кода (АТНМ)
 * </p>
 * <p>
 * ExcisableMarkedWithCode - Подакцизный товар с маркировкой с кодом (АТМ)
 * </p>
 * <p>
 * MarkedWithoutCode - Товар с маркировкой без кода, не подакцизный (ТНМ)
 * </p>
 * <p>
 * MarkedWithCode - Товар с маркировкой с кодом, не подакцизный (ТМ)
 * </p>
 */
public enum SignCalculationObject {

    /** Не применяется. */
    NotApplicable(0),

    /** Товар (за исключением подакцизного). */
    Goods(1),

    /** Подакцизный товар. */
    ExcisableGoods(2),

    /** Работа. */
    Work(3),

    /** Услуга. */
    Service(4),

    /** Ставка (азартные игры). */
    GamblingStake(5),

    /** Выигрыш (азартные игры). */
    GamblingPrize(6),

    /** Лотерейный билет или ставка. */
    LotteryTicket(7),

    /** Выигрыш в лотерее. */
    LotteryPrize(8),

    /** Право на использование РИД или средств индивидуализации. */
    IntellectualProperty(9),

    /** Аванс, задаток, предоплата и аналогичные предметы расчёта. */
    Advance(10),

    /** Агентское вознаграждение. */
    AgentFee(11),

    /** Выплата (взнос, пени, штраф, вознаграждение, бонус и т.п.). */
    Payout(12),

    /** Иной предмет расчёта. */
    Other(13),

    /** Имущественное право. */
    PropertyRight(14),

    /** Внереализационный доход. */
    NonOperatingIncome(15),

    /** Иные платежи и взносы. */
    OtherPayments(16),

    /** Торговый сбор. */
    TradeFee(17),

    /** Туристический налог. */
    TouristTax(18),

    /** Залог. */
    Deposit(19),

    /** Расход. */
    Expense(20),

    /** Взносы на ОПС ИП. */
    PensionContributionIp(21),

    /** Взносы на ОПС. */
    PensionContribution(22),

    /** Взносы на ОМС ИП. */
    MedicalContributionIp(23),

    /** Взносы на ОМС. */
    MedicalContribution(24),

    /** Взносы на ОСС. */
    SocialContribution(25),

    /** Платёж казино. */
    CasinoPayment(26),

    /** Выдача денежных средств банковским платёжным агентом. */
    CashWithdrawalByAgent(27),

    /** Подакцизный товар с маркировкой без кода (АТНМ). */
    ExcisableMarkedWithoutCode(30),

    /** Подакцизный товар с маркировкой с кодом (АТМ). */
    ExcisableMarkedWithCode(31),

    /** Товар с маркировкой без кода, не подакцизный (ТНМ). */
    MarkedWithoutCode(32),

    /** Товар с маркировкой с кодом, не подакцизный (ТМ). */
    MarkedWithCode(33);

    private final int value;

    SignCalculationObject(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static SignCalculationObject fromValue(int value) {
        for (SignCalculationObject item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
