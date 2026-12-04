package rbsoftskkm.dto.enums;

/** Статус выполнения задачи печати в очереди. */
public enum QueueTaskStatus {

    /** Новая задача, обработка ещё не началась (в очереди). */
    New(0),

    /** Задача отправлена на выполнение. */
    Sent(1),

    /** Задача удачно обработана. */
    Ok(2),

    /** Задача вернулась из обработки с ошибкой. */
    Error(-1);

    private final int value;

    QueueTaskStatus(int value) {
        this.value = value;
    }

    /** Числовое значение элемента. */
    public int getValue() {
        return value;
    }

    /** Элемент по числовому значению. Нет такого значения — null. */
    public static QueueTaskStatus fromValue(int value) {
        for (QueueTaskStatus item : values())
            if (item.value == value)
                return item;
        return null;
    }
}
