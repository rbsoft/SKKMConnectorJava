package Dto.Results;

import Dto.Enums.*;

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
