package by.bntu.fitr.checkers.model;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

/** Проверяет начальную позицию и пограничные случаи игровой модели без Spring и MySQL. */
class GameRulesTest {

    /** Проверяет количество фигур, ориентацию и набор первых действий. */
    @Test
    void initialPosition() {
        Board board = Board.initial();
        String encoded = board.encode();
        assertEquals(12, encoded.chars().filter(c -> c == 'w').count());
        assertEquals(12, encoded.chars().filter(c -> c == 'b').count());
        assertEquals(new Piece(Color.BLACK, false), board.at(p(0, 1)));
        assertEquals(new Piece(Color.WHITE, false), board.at(p(7, 0)));
        assertNull(board.at(p(3, 0)));
        assertEquals(7, GameRules.legalMoves(board, Color.WHITE, null).size());
        assertEquals(encoded, Board.decode(encoded).encode());
    }

    /** Проверяет обычный ход и передачу очереди чёрным. */
    @Test
    void ordinaryMove() {
        Board board = Board.initial();
        MoveOutcome result = GameRules.play(board, Color.WHITE, null, p(5, 0), p(4, 1));
        assertNull(board.at(p(5, 0)));
        assertEquals(new Piece(Color.WHITE, false), board.at(p(4, 1)));
        assertEquals(Color.BLACK, result.nextTurn());
        assertNull(result.forced());
        assertNull(result.winner());
    }

    /** Проверяет запрет движения простой шашки назад без взятия. */
    @Test
    void manCannotStepBack() {
        Board board = fixture(p(3, 2), 'w', p(0, 1), 'b');
        String initial = board.encode();
        assertThrows(InvalidMoveException.class,
                () -> GameRules.play(board, Color.WHITE, null, p(3, 2), p(4, 3)));
        assertEquals(initial, board.encode());
    }

    /** Проверяет отклонение хода чужой фигурой без изменения доски. */
    @Test
    void wrongColor() {
        Board board = Board.initial();
        String initial = board.encode();
        assertThrows(InvalidMoveException.class,
                () -> GameRules.play(board, Color.WHITE, null, p(2, 1), p(3, 0)));
        assertEquals(initial, board.encode());
    }

    /** Проверяет глобальный приоритет взятия другой фигурой. */
    @Test
    void captureIsMandatory() {
        Board board = fixture(p(5, 0), 'w', p(5, 4), 'w', p(4, 1), 'b');
        String initial = board.encode();
        assertEquals(1, GameRules.legalMoves(board, Color.WHITE, null).size());
        assertThrows(InvalidMoveException.class,
                () -> GameRules.play(board, Color.WHITE, null, p(5, 4), p(4, 5)));
        assertEquals(initial, board.encode());
    }

    /** Проверяет взятие назад и немедленное удаление перескоченной фигуры. */
    @Test
    void backwardCapture() {
        Board board = fixture(p(3, 2), 'w', p(4, 3), 'b', p(0, 1), 'b');
        MoveOutcome result = GameRules.play(board, Color.WHITE, null, p(3, 2), p(5, 4));
        assertEquals(p(4, 3), result.move().captured());
        assertNull(board.at(p(4, 3)));
        assertEquals(new Piece(Color.WHITE, false), board.at(p(5, 4)));
    }

    /** Проверяет запрет прыжка через свою шашку и на занятую клетку. */
    @Test
    void blockedCapture() {
        Board board = fixture(p(5, 2), 'w', p(4, 1), 'w', p(4, 3), 'b', p(3, 4), 'b');
        assertThrows(InvalidMoveException.class,
                () -> GameRules.play(board, Color.WHITE, null, p(5, 2), p(3, 0)));
        assertThrows(InvalidMoveException.class,
                () -> GameRules.play(board, Color.WHITE, null, p(5, 2), p(3, 4)));
    }

    /** Проверяет продолжение серии той же фигурой и смену очереди после второго прыжка. */
    @Test
    void captureChain() {
        Board board = fixture(p(5, 0), 'w', p(5, 4), 'w', p(4, 1), 'b', p(2, 3), 'b', p(0, 1), 'b');
        MoveOutcome first = GameRules.play(board, Color.WHITE, null, p(5, 0), p(3, 2));
        assertEquals(Color.WHITE, first.nextTurn());
        assertEquals(p(3, 2), first.forced());
        assertThrows(InvalidMoveException.class,
                () -> GameRules.play(board, Color.WHITE, first.forced(), p(5, 4), p(4, 5)));
        MoveOutcome second = GameRules.play(board, Color.WHITE, first.forced(), p(3, 2), p(1, 4));
        assertEquals(Color.BLACK, second.nextTurn());
        assertNull(second.forced());
        assertNull(board.at(p(2, 3)));
    }

    /** Проверяет, что шашка сразу становится дамкой в середине серии и сохраняет её вид. */
    @Test
    void promotionDuringChain() {
        Board board = fixture(p(2, 1), 'w', p(1, 2), 'b', p(1, 4), 'b', p(7, 0), 'B');
        MoveOutcome first = GameRules.play(board, Color.WHITE, null, p(2, 1), p(0, 3));
        assertEquals(new Piece(Color.WHITE, true), board.at(p(0, 3)));
        assertEquals(p(0, 3), first.forced());
        GameRules.play(board, Color.WHITE, first.forced(), p(0, 3), p(2, 5));
        assertEquals(new Piece(Color.WHITE, true), board.at(p(2, 5)));
    }

    /** Проверяет обычное движение дамки назад и ограничение её дальности. */
    @Test
    void shortKing() {
        Board board = fixture(p(3, 2), 'W', p(0, 1), 'b');
        assertThrows(InvalidMoveException.class,
                () -> GameRules.play(board, Color.WHITE, null, p(3, 2), p(5, 4)));
        GameRules.play(board, Color.WHITE, null, p(3, 2), p(4, 3));
        assertEquals(new Piece(Color.WHITE, true), board.at(p(4, 3)));
    }

    /** Проверяет присуждение победы после взятия последней фигуры. */
    @Test
    void winByCapture() {
        Board board = fixture(p(5, 0), 'w', p(4, 1), 'b');
        MoveOutcome result = GameRules.play(board, Color.WHITE, null, p(5, 0), p(3, 2));
        assertEquals(Color.WHITE, result.winner());
        assertNull(result.forced());
    }

    /** Проверяет победу, если у соперника осталась фигура, но её единственное направление закрыто. */
    @Test
    void winByBlocking() {
        Board board = fixture(p(6, 1), 'b', p(7, 0), 'w', p(5, 2), 'w', p(4, 3), 'w', p(6, 3), 'W');
        MoveOutcome result = GameRules.play(board, Color.WHITE, null, p(6, 3), p(7, 2));
        assertEquals(Color.WHITE, result.winner());
        assertEquals(new Piece(Color.BLACK, false), board.at(p(6, 1)));
    }

    /** Проверяет границы координат и недопустимые записи доски. */
    @Test
    void invalidCoordinatesAndState() {
        assertThrows(IllegalArgumentException.class, () -> new Position(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> Position.fromIndex(64));
        assertThrows(IllegalArgumentException.class, () -> Board.decode("."));
        assertThrows(IllegalArgumentException.class, () -> Board.decode("w" + ".".repeat(63)));
    }

    /** Сокращает создание координат в описаниях контрольных позиций. */
    private static Position p(int row, int col) {
        return new Position(row, col);
    }

    /** Создаёт контрольную позицию из пар «клетка, код фигуры». */
    private static Board fixture(Object... placements) {
        char[] state = new char[Board.SIZE * Board.SIZE];
        Arrays.fill(state, '.');
        for (int i = 0; i < placements.length; i += 2) {
            Position square = (Position) placements[i];
            state[square.index()] = (char) placements[i + 1];
        }
        return Board.decode(new String(state));
    }
}
