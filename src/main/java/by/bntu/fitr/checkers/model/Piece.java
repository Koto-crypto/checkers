package by.bntu.fitr.checkers.model;

import java.util.Objects;

/** Неизменяемая фигура, заданная цветом и признаком дамки. */
public record Piece(Color color, boolean king) {

    /** Проверяет наличие цвета фигуры. */
    public Piece {
        Objects.requireNonNull(color, "Цвет фигуры обязателен.");
    }

    /** Возвращает дамку того же цвета на последней горизонтали или исходную фигуру. */
    Piece afterLanding(Position square) {
        if (!king && square.row() == color.promotionRow()) {
            return new Piece(color, true);
        }
        return this;
    }

    /** Возвращает односимвольный код фигуры для сохранения позиции. */
    char code() {
        if (color == Color.WHITE) {
            return king ? 'W' : 'w';
        }
        return king ? 'B' : 'b';
    }

    /** Расшифровывает код фигуры. Точка означает пустую клетку. */
    static Piece decode(char code) {
        return switch (code) {
            case '.' -> null;
            case 'w' -> new Piece(Color.WHITE, false);
            case 'W' -> new Piece(Color.WHITE, true);
            case 'b' -> new Piece(Color.BLACK, false);
            case 'B' -> new Piece(Color.BLACK, true);
            default -> throw new IllegalArgumentException("Неизвестный код фигуры: " + code);
        };
    }
}
