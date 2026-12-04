package rbsoftskkm.dto.results;

import rbsoftskkm.dto.enums.*;

/** Элемент списка ККТ */
public class DeviceListResponse {
    /** Имя устройства. */
    public String DeviceName;

    /** Тип драйвера */
    public DeviceType Driver;

    /** Имя пула, в который входит устройство. */
    public String Pool;

    /** Описание статуса устройства. */
    public String DeviceStatusDescription;
}
