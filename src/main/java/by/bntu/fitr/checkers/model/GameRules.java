package by.bntu.fitr.checkers.model;

import java.util.ArrayList;
import java.util.List;

/** Формирует допустимые действия и применяет переходы учебного варианта шашек. */
public final class GameRules {

    private static final int[][] DIAGONALS = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};

    /** Запрещает создание экземпляра, поскольку правила не хранят состояние партии. */
    private GameRules() {}

    /** Ищет сначала обязательные взятия, ограничивая поиск одной фигурой во время серии. */
    public static List<LegalMove> legalMoves(Board board, Color color, Position forced) {
        if (forced != null) {
            Piece piece = board.at(forced);
            return piece != null && piece.color() == color ? captures(board, forced, color) : List.of();
        }

        List<Position> pieces = piecesOf(board, color);
        List<LegalMove> captures = new ArrayList<>();
        for (Position from : pieces) {
            captures.addAll(captures(board, from, color));
        }
        if (!captures.isEmpty()) {
            return captures;
        }

        List<LegalMove> steps = new ArrayList<>();
        for (Position from : pieces) {
            addSteps(board, from, board.at(from), steps);
        }
        return steps;
    }

    /** Проверяет выбранные клетки, применяет ход и определяет очередь или победителя. */
    public static MoveOutcome play(Board board, Color turn, Position forced, Position from, Position to) {
        if (forced != null && !forced.equals(from)) {
            throw new InvalidMoveException("Продолжите взятие выделенной фигурой.");
        }
        Piece piece = board.at(from);
        if (piece == null || piece.color() != turn) {
            throw new InvalidMoveException("Выберите фигуру стороны, которой принадлежит ход.");
        }
        List<LegalMove> allowed = legalMoves(board, turn, forced);
        for (LegalMove move : allowed) {
            if (move.from().equals(from) && move.to().equals(to)) {
                board.apply(move);
                if (move.captured() != null && !captures(board, to, turn).isEmpty()) {
                    return new MoveOutcome(move, turn, to, null);
                }
                Color next = turn.opposite();
                Color winner = legalMoves(board, next, null).isEmpty() ? turn : null;
                return new MoveOutcome(move, next, null, winner);
            }
        }
        if (forced != null || (!allowed.isEmpty() && allowed.get(0).captured() != null)) {
            throw new InvalidMoveException("Взятие обязательно. Выберите допустимый прыжок.");
        }
        throw new InvalidMoveException("Фигура не может переместиться на выбранную клетку.");
    }

    /** Собирает координаты фигур выбранной стороны для глобальной проверки взятий. */
    private static List<Position> piecesOf(Board board, Color color) {
        List<Position> pieces = new ArrayList<>();
        for (int index = 0; index < Board.SIZE * Board.SIZE; index++) {
            Position square = Position.fromIndex(index);
            Piece piece = board.at(square);
            if (piece != null && piece.color() == color) {
                pieces.add(square);
            }
        }
        return pieces;
    }

    /** Проверяет четыре направления короткого прыжка через соседнюю фигуру противника. */
    private static List<LegalMove> captures(Board board, Position from, Color color) {
        List<LegalMove> moves = new ArrayList<>();
        for (int[] delta : DIAGONALS) {
            int row = from.row() + 2 * delta[0];
            int col = from.col() + 2 * delta[1];
            if (!Position.isOnBoard(row, col)) {
                continue;
            }
            Position to = new Position(row, col);
            Position middle = new Position(from.row() + delta[0], from.col() + delta[1]);
            Piece crossed = board.at(middle);
            if (board.at(to) == null && crossed != null && crossed.color() != color) {
                moves.add(new LegalMove(from, to, middle));
            }
        }
        return moves;
    }

    /** Добавляет обычные шаги на свободные соседние клетки с учётом типа фигуры. */
    private static void addSteps(Board board, Position from, Piece piece, List<LegalMove> steps) {
        for (int[] delta : DIAGONALS) {
            if (!piece.king() && delta[0] != piece.color().forward()) {
                continue;
            }
            int row = from.row() + delta[0];
            int col = from.col() + delta[1];
            if (Position.isOnBoard(row, col)) {
                Position to = new Position(row, col);
                if (board.at(to) == null) {
                    steps.add(new LegalMove(from, to, null));
                }
            }
        }
    }
}
