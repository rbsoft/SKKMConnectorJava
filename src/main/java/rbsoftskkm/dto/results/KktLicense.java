package rbsoftskkm.dto.results;

import java.time.LocalDateTime;

/** Лицензия ККТ */
public class KktLicense {
    /** Номер лицензии. */
    public int Number;

    /** Наименование лицензии. */
    public String Name;

    /** Действует с. */
    public LocalDateTime ValidFrom = LocalDateTime.of(1, 1, 1, 0, 0);

    /** Действует до. */
    public LocalDateTime ValidUntil = LocalDateTime.of(1, 1, 1, 0, 0);

    /** Версия узла */
    public String UnitVersion;

    /** Описание лицензии. */
    public String Description;

    /** Признак активной лицензии. */
    public boolean IsActive;
}
