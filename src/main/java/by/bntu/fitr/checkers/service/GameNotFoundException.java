package by.bntu.fitr.checkers.service;

/** Сообщает о попытке прочитать или изменить партию с неизвестным идентификатором. */
public class GameNotFoundException extends RuntimeException {

    /** Добавляет запрошенный идентификатор в сообщение для пользователя. */
    public GameNotFoundException(long id) {
        super("Партия №" + id + " не найдена.");
    }
}
