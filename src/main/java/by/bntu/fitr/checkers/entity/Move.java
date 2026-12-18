package by.bntu.fitr.checkers.entity;

import by.bntu.fitr.checkers.model.Color;
import by.bntu.fitr.checkers.model.LegalMove;
import jakarta.persistence.*;

/** Фиксирует один принятый шаг или прыжок в журнале партии. */
@Entity
@Table(name = "moves")
public class Move {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @Column(name = "position_version", nullable = false)
    private long positionVersion;

    @Enumerated(EnumType.STRING)
    @Column(name = "move_color", nullable = false, length = 5)
    private Color color;

    @Column(name = "from_square", nullable = false)
    private int fromSquare;

    @Column(name = "to_square", nullable = false)
    private int toSquare;

    @Column(name = "captured_square")
    private Integer capturedSquare;

    /** Предоставляет конструктор без параметров для JPA. */
    protected Move() {}

    /** Создаёт запись с версией, присвоенной позиции после принятого действия. */
    public Move(Game game, Color color, LegalMove action) {
        this.game = game;
        this.positionVersion = game.getVersion();
        this.color = color;
        this.fromSquare = action.from().index();
        this.toSquare = action.to().index();
        this.capturedSquare = action.captured() == null ? null : action.captured().index();
    }
}
