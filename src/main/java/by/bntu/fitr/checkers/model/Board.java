package by.bntu.fitr.checkers.model;

/** Хранит игровые клетки и преобразует позицию в компактную построчную запись. */
public final class Board {

    public static final int SIZE = 8;
    private final Piece[][] cells = new Piece[SIZE][SIZE];

    /** Создаёт пустую доску для последующей расстановки или восстановления. */
    private Board() {}

    /** Расставляет 12 чёрных и 12 белых простых шашек на тёмных клетках. */
    public static Board initial() {
        Board board = new Board();
        for (int index = 0; index < SIZE * SIZE; index++) {
            Position square = Position.fromIndex(index);
            if (square.dark() && square.row() < 3) {
                board.set(square, new Piece(Color.BLACK, false));
            } else if (square.dark() && square.row() >= SIZE - 3) {
                board.set(square, new Piece(Color.WHITE, false));
            }
        }
        return board;
    }

    /** Восстанавливает доску из 64 символов и проверяет, что фигуры стоят на тёмных клетках. */
    public static Board decode(String state) {
        if (state.length() != SIZE * SIZE) {
            throw new IllegalArgumentException("Для записи доски требуется 64 символа.");
        }
        Board board = new Board();
        for (int index = 0; index < state.length(); index++) {
            Position square = Position.fromIndex(index);
            Piece piece = Piece.decode(state.charAt(index));
            if (piece != null && !square.dark()) {
                throw new IllegalArgumentException("Фигура на светлой клетке недопустима.");
            }
            board.set(square, piece);
        }
        return board;
    }

    /** Записывает каждую клетку одним символом в порядке строк от верхней к нижней. */
    public String encode() {
        StringBuilder state = new StringBuilder(SIZE * SIZE);
        for (Piece[] row : cells) {
            for (Piece piece : row) {
                state.append(piece == null ? '.' : piece.code());
            }
        }
        return state.toString();
    }

    /** Возвращает фигуру, находящуюся на клетке, или null для пустой клетки. */
    public Piece at(Position square) {
        return cells[square.row()][square.col()];
    }

    /** Применяет уже проверенное правилами действие и учитывает превращение после приземления. */
    void apply(LegalMove move) {
        Piece piece = at(move.from());
        set(move.from(), null);
        if (move.captured() != null) {
            set(move.captured(), null);
        }
        set(move.to(), piece.afterLanding(move.to()));
    }

    /** Изменяет значение одной клетки во внутреннем массиве. */
    private void set(Position square, Piece piece) {
        cells[square.row()][square.col()] = piece;
    }
}
