package rbsoftskkm.dto.results;

/** Строка таблицы */
public final class ReportValue {
    /** Ключ поля в JSON ответа */
    public String Key = "";

    /**
     * Значение поля строкой: логическое — {@code True} или {@code False}, число — как в ответе,
     * известное перечисление — именем элемента ({@code ShiftState} со значением 2 даёт {@code Opened}), пустое (null) — пустая строка.
     */
    public String Value = "";

    /** Описание поля. */
    public String Description = "";
}
