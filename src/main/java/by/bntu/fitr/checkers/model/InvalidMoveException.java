package by.bntu.fitr.checkers.model;

/** Обозначает отклонённое действие игрока и содержит сообщение для интерфейса. */
public class InvalidMoveException extends RuntimeException {

    /** Создаёт исключение с понятной игроку причиной отклонения. */
    public InvalidMoveException(String message) {
        super(message);
    }
}
