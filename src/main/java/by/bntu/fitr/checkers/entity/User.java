package by.bntu.fitr.checkers.entity;

import by.bntu.fitr.checkers.model.Color;
import by.bntu.fitr.checkers.model.Player;
import jakarta.persistence.*;

/** Хранит отображаемое имя участника. Цвет определяется его стороной в партии. */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "display_name", nullable = false, length = 50)
    private String displayName;

    /** Предоставляет конструктор без параметров для загрузки сущности средствами JPA. */
    protected User() {}

    /** Создаёт профиль из уже проверенного и нормализованного имени. */
    public User(String displayName) {
        this.displayName = displayName;
    }

    /** Возвращает участника в контексте назначенного ему цвета. */
    public Player toPlayer(Color color) {
        return new Player(color, displayName);
    }
}
