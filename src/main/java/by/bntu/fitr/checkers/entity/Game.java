package by.bntu.fitr.checkers.entity;

import by.bntu.fitr.checkers.model.Board;
import by.bntu.fitr.checkers.model.Color;
import by.bntu.fitr.checkers.model.MoveOutcome;
import by.bntu.fitr.checkers.model.Player;
import by.bntu.fitr.checkers.model.Position;
import jakarta.persistence.*;
import java.time.Instant;

/** Сохраняет участников и последнее подтверждённое состояние одной партии. */
@Entity
@Table(name = "games")
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "white_user_id", nullable = false)
    private User white;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "black_user_id", nullable = false)
    private User black;

    @Column(name = "board_state", nullable = false, length = 64)
    private String boardState;

    @Enumerated(EnumType.STRING)
    @Column(name = "turn_color", nullable = false, length = 5)
    private Color turn;

    @Column(name = "forced_square")
    private Integer forcedSquare;

    @Enumerated(EnumType.STRING)
    @Column(name = "winner_color", length = 5)
    private Color winner;

    @Version
    @Column(nullable = false)
    private long version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /** Предоставляет конструктор без параметров для JPA. */
    protected Game() {}

    /** Назначает стороны, расставляет фигуры и передаёт право первого хода белым. */
    public Game(User white, User black) {
        this.white = white;
        this.black = black;
        this.boardState = Board.initial().encode();
        this.turn = Color.WHITE;
        this.createdAt = Instant.now();
    }

    /** Возвращает идентификатор, присвоенный базой данных. */
    public long getId() {
        return id;
    }

    /** Возвращает версию, управляемую JPA при записи состояния. */
    public long getVersion() {
        return version;
    }

    /** Возвращает сторону, которой принадлежит следующий ход, если партия активна. */
    public Color getTurn() {
        return turn;
    }

    /** Возвращает цвет победителя или null для активной партии. */
    public Color getWinner() {
        return winner;
    }

    /** Восстанавливает независимую доску из сохранённой записи. */
    public Board readBoard() {
        return Board.decode(boardState);
    }

    /** Возвращает координаты фигуры, которая должна продолжать взятие. */
    public Position readForcedSquare() {
        return forcedSquare == null ? null : Position.fromIndex(forcedSquare);
    }

    /** Возвращает сведения о белой стороне для ответа браузеру. */
    public Player whitePlayer() {
        return white.toPlayer(Color.WHITE);
    }

    /** Возвращает сведения о чёрной стороне для ответа браузеру. */
    public Player blackPlayer() {
        return black.toPlayer(Color.BLACK);
    }

    /** Записывает позицию и служебные признаки после перехода, разрешённого правилами. */
    public void update(Board board, MoveOutcome outcome) {
        boardState = board.encode();
        turn = outcome.nextTurn();
        forcedSquare = outcome.forced() == null ? null : outcome.forced().index();
        winner = outcome.winner();
    }
}
