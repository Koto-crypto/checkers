package by.bntu.fitr.checkers.service;

import by.bntu.fitr.checkers.model.Color;
import by.bntu.fitr.checkers.model.Player;
import by.bntu.fitr.checkers.model.Position;
import java.util.List;

/** Состояние партии для представления. Перечисляет только занятые клетки и доступные действия. */
public record GameView(long id, long version, Player white, Player black, Color turn, Color winner,
                       Position forced, List<Figure> pieces, List<Action> legalMoves) {

    /** Описывает фигуру и клетку, на которой она находится. */
    public record Figure(Position square, Color color, boolean king) {}

    /** Описывает исходную клетку и назначение для доступного действия. */
    public record Action(Position from, Position to) {}
}
