package rbsoftskkm.dto.positions;

import java.util.ArrayList;
import rbsoftskkm.core.SkkmConnector;

/** Таблица строк документа {@link SkkmConnector#Positions}. */
public final class PositionTable extends ArrayList<Position> {
    /** Добавляет пустую строку и возвращает её — так добавляются штрихкод, картинка и разделительная линия. */
    public Position Add() {
        var row = new Position();
        add(row);
        return row;
    }
}
