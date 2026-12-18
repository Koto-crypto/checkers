package by.bntu.fitr.checkers.model;

/** Цвет стороны, направление движения простой шашки и её горизонталь превращения. */
public enum Color {
    WHITE(-1, 0),
    BLACK(1, 7);

    private final int forward;
    private final int promotionRow;

    /** Задаёт изменение номера строки при ходе вперёд и номер последней горизонтали. */
    Color(int forward, int promotionRow) {
        this.forward = forward;
        this.promotionRow = promotionRow;
    }

    /** Возвращает изменение номера строки при ходе вперёд. */
    public int forward() {
        return forward;
    }

    /** Возвращает номер строки, в которой простая шашка становится дамкой. */
    public int promotionRow() {
        return promotionRow;
    }

    /** Возвращает цвет соперника. */
    public Color opposite() {
        return this == WHITE ? BLACK : WHITE;
    }
}
