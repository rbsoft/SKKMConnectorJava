package rbsoftskkm.dto.results;

/** Результат проверки одного кода маркировки (CodeMarkInfo и элемент codes). */
public final class CodeMarkInfo {
    /** Полный КИ/КиЗ. */
    public String Cis = "";

    /** PNG DataMatrix в Base64. */
    public String DataMatrix = "";

    /** Структура КИ/КиЗ валидна. */
    public boolean Valid;

    /** КИ/КиЗ без криптоподписи. */
    public String PrintView = "";

    /** Товарные группы. */
    public int[] GroupIds = new int[0];

    /** Криптопроверка пройдена. */
    public boolean Verified;

    /** Статус «В обороте». */
    public boolean Realizable;

    /** КМ нанесён на упаковку. */
    public boolean Utilised;

    /** КМ найден. */
    public boolean Found;

    /** Срок годности. */
    public String ExpireDate = "";

    /** Вариативные сроки годности. */
    public String VariableExpirations = "";

    /** Дата производства. */
    public String ProductionDate = "";

    /** Вес, г. */
    public Integer ProductWeight;

    /** Ветеринарный документ. */
    public String PrVetDocument = "";

    /** КМ принадлежит ИНН из запроса. */
    public Boolean IsOwner;

    /** Код ошибки проверки КМ. 0 — ошибки нет. */
    public Integer ErrorCode;

    /** Сервисный код элемента. */
    public String ServiceCode = "";

    /** Текст ошибки. */
    public String Message = "";

    /** Прослеживаемость в товарной группе включена. */
    public boolean IsTracking;

    /** Товар продан. */
    public boolean Sold;

    /** GTIN. */
    public String Gtin = "";

    /** Тип упаковки. */
    public String PackageType = "";

    /** КИ агрегата. */
    public String Parent = "";

    /** ИНН производителя. */
    public String ProducerInn = "";

    /** Максимальная розничная цена, коп. */
    public Integer Mrp;

    /** Серая зона. */
    public boolean GrayZone;

    /** Единая минимальная цена, коп. */
    public Integer Smp;

    /** КМ заблокирован. */
    public boolean IsBlocked;

    /** Некорректный GTIN. */
    public boolean IsGreyGtin;

    /** Органы, установившие блокировку. */
    public String[] Ogvs = new String[0];

    /** Количество единиц, объём или вес во вложении. */
    public Integer InnerUnitCount;

    /** Продано или возвращено. */
    public Integer SoldUnitCount;

    /** Номер серии. */
    public String ProductionSerialNumber = "";

    /** Номер партии. */
    public String ProductionBatchNumber = "";

    /** Заводской номер. */
    public String FactorySerialNumber = "";

    /** Ёмкость групповой упаковки. */
    public Integer PackageQuantity;

    /** Выбытие, допускающее продажу. */
    public Integer EliminationState;
}
