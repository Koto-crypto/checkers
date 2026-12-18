package by.bntu.fitr.checkers.model;

/** Координаты клетки с началом в левом верхнем углу и индексами от 0 до 7. */
public record Position(int row, int col) {

    /** Проверяет диапазон обеих координат перед созданием клетки. */
    public Position {
        if (!isOnBoard(row, col)) {
            throw new IllegalArgumentException("Координаты клетки должны лежать в диапазоне от 0 до 7.");
        }
    }

    /** Проверяет координаты до построения клетки, например при поиске прыжка у края. */
    public static boolean isOnBoard(int row, int col) {
        return row >= 0 && row < Board.SIZE && col >= 0 && col < Board.SIZE;
    }

    /** Восстанавливает координаты по индексу в построчной записи доски. */
    public static Position fromIndex(int index) {
        if (index < 0 || index >= Board.SIZE * Board.SIZE) {
            throw new IllegalArgumentException("Индекс клетки должен лежать в диапазоне от 0 до 63.");
        }
        return new Position(index / Board.SIZE, index % Board.SIZE);
    }

    /** Возвращает построчный индекс клетки для хранения в базе данных. */
    public int index() {
        return row * Board.SIZE + col;
    }

    /** Определяет цвет по чётности суммы строки и столбца. */
    public boolean dark() {
        return (row + col) % 2 == 1;
    }
}
