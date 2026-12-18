package by.bntu.fitr.checkers.web;

import by.bntu.fitr.checkers.model.Position;
import by.bntu.fitr.checkers.service.GameService;
import by.bntu.fitr.checkers.service.GameView;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;

/** Публикует операции создания партии, чтения позиции и отправки одного действия. */
@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameService games;

    /** Получает сервис, который выполняет прикладные операции с партиями. */
    public GameController(GameService games) {
        this.games = games;
    }

    /** Нормализует имена и возвращает созданную партию с заголовком Location. */
    @PostMapping
    public ResponseEntity<GameView> create(@Valid @RequestBody CreateGame body) {
        GameView state = games.create(normalizeName(body.whiteName()), normalizeName(body.blackName()));
        return ResponseEntity.created(URI.create("/api/games/" + state.id())).body(state);
    }

    /** Возвращает сохранённую позицию по положительному идентификатору. */
    @GetMapping("/{id}")
    public GameView read(@PathVariable @Positive long id) {
        return games.read(id);
    }

    /** Передаёт проверенные координаты и ожидаемую версию в сервис. */
    @PostMapping("/{id}/moves")
    public GameView move(@PathVariable @Positive long id, @Valid @RequestBody SubmitMove body) {
        return games.move(id, body.version(), body.from().toPosition(), body.to().toPosition());
    }

    /** Убирает пробелы по краям и проверяет длину фактического имени. */
    private String normalizeName(String input) {
        String name = input.strip();
        if (name.isEmpty() || name.codePointCount(0, name.length()) > 50) {
            throw new IllegalArgumentException("Имя каждого участника должно содержать от 1 до 50 символов.");
        }
        return name;
    }

    /** Объект запроса на создание партии. Порядок имён соответствует цветам. */
    public record CreateGame(@NotNull String whiteName, @NotNull String blackName) {}

    /** Объект запроса на обычный ход или один прыжок. */
    public record SubmitMove(@NotNull @PositiveOrZero Long version, @NotNull @Valid Square from,
                             @NotNull @Valid Square to) {}

    /** Входные координаты с проверкой наличия и границ каждого индекса. */
    public record Square(@NotNull @Min(0) @Max(7) Integer row, @NotNull @Min(0) @Max(7) Integer col) {

        /** Преобразует прошедшие валидацию координаты в объект игровой модели. */
        Position toPosition() {
            return new Position(row, col);
        }
    }
}
