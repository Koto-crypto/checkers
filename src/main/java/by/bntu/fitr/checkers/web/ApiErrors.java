package by.bntu.fitr.checkers.web;

import by.bntu.fitr.checkers.model.InvalidMoveException;
import by.bntu.fitr.checkers.service.GameNotFoundException;
import by.bntu.fitr.checkers.service.StaleGameException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Преобразует известные ошибки в HTTP-статусы и сообщения на русском языке. */
@RestControllerAdvice
public class ApiErrors {

    private static final Logger LOG = LoggerFactory.getLogger(ApiErrors.class);

    /** Возвращает 400 при неверных полях, идентификаторе или формате JSON. */
    @ExceptionHandler({MethodArgumentNotValidException.class, HandlerMethodValidationException.class,
            MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<Message> badRequest() {
        return reply(HttpStatus.BAD_REQUEST, "Проверьте обязательные поля, координаты, версию и формат запроса.");
    }

    /** Возвращает 400 и объясняет ограничение на имя участника. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Message> invalidArgument(IllegalArgumentException error) {
        return reply(HttpStatus.BAD_REQUEST, error.getMessage());
    }

    /** Возвращает 404, если записи о партии нет. */
    @ExceptionHandler(GameNotFoundException.class)
    public ResponseEntity<Message> notFound(GameNotFoundException error) {
        return reply(HttpStatus.NOT_FOUND, error.getMessage());
    }

    /** Возвращает 422 для запроса, который нарушает правила или относится к закрытой партии. */
    @ExceptionHandler(InvalidMoveException.class)
    public ResponseEntity<Message> illegalMove(InvalidMoveException error) {
        return reply(HttpStatus.UNPROCESSABLE_ENTITY, error.getMessage());
    }

    /** Возвращает 409 после проверки устаревшей версии или конфликта записи в JPA. */
    @ExceptionHandler({StaleGameException.class, OptimisticLockingFailureException.class})
    public ResponseEntity<Message> conflict() {
        return reply(HttpStatus.CONFLICT, new StaleGameException().getMessage());
    }

    /** Возвращает 503 при недоступности базы и записывает подробности в серверный журнал. */
    @ExceptionHandler({CannotCreateTransactionException.class, DataAccessResourceFailureException.class})
    public ResponseEntity<Message> unavailable(RuntimeException error) {
        LOG.warn("Ошибка подключения к базе данных.", error);
        return reply(HttpStatus.SERVICE_UNAVAILABLE, "База данных временно недоступна.");
    }

    /** Формирует единое тело ответа для клиентского обработчика ошибок. */
    private ResponseEntity<Message> reply(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new Message(message));
    }

    /** Текстовое сообщение для вывода рядом с игровой доской. */
    public record Message(String message) {}
}
