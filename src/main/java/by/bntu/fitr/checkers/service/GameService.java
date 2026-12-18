package by.bntu.fitr.checkers.service;

import by.bntu.fitr.checkers.entity.Game;
import by.bntu.fitr.checkers.entity.Move;
import by.bntu.fitr.checkers.entity.User;
import by.bntu.fitr.checkers.model.*;
import by.bntu.fitr.checkers.repository.GameRepository;
import by.bntu.fitr.checkers.repository.MoveRepository;
import by.bntu.fitr.checkers.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

/** Координирует работу предметной модели и репозиториев в рамках транзакций. */
@Service
public class GameService {

    private final UserRepository users;
    private final GameRepository games;
    private final MoveRepository moves;

    /** Получает репозитории участников, партий и журнала через конструктор. */
    public GameService(UserRepository users, GameRepository games, MoveRepository moves) {
        this.users = users;
        this.games = games;
        this.moves = moves;
    }

    /** Создаёт профили участников и сохраняет новую партию с начальной позицией. */
    @Transactional
    public GameView create(String whiteName, String blackName) {
        User white = users.save(new User(whiteName));
        User black = users.save(new User(blackName));
        Game game = games.save(new Game(white, black));
        return viewOf(game, game.readBoard());
    }

    /** Загружает текущее состояние по идентификатору партии. */
    @Transactional(readOnly = true)
    public GameView read(long id) {
        Game game = findGame(id);
        return viewOf(game, game.readBoard());
    }

    /** Применяет одно действие, атомарно записывая позицию и строку журнала. */
    @Transactional
    public GameView move(long id, long version, Position from, Position to) {
        Game game = findGame(id);
        if (game.getVersion() != version) {
            throw new StaleGameException();
        }
        if (game.getWinner() != null) {
            throw new InvalidMoveException("Партия завершена.");
        }
        Board board = game.readBoard();
        Color movingSide = game.getTurn();
        MoveOutcome outcome = GameRules.play(board, movingSide, game.readForcedSquare(), from, to);
        game.update(board, outcome);

        // Сначала Hibernate проверяет версию при UPDATE. Транзакция ещё не завершена.
        games.flush();
        moves.save(new Move(game, movingSide, outcome.move()));
        return viewOf(game, board);
    }

    /** Возвращает сущность или сообщает контроллеру об отсутствующей партии. */
    private Game findGame(long id) {
        return games.findById(id).orElseThrow(() -> new GameNotFoundException(id));
    }

    /** Собирает данные для браузера, включая допустимые назначения для подсветки. */
    private GameView viewOf(Game game, Board board) {
        List<GameView.Figure> figures = new ArrayList<>();
        for (int index = 0; index < Board.SIZE * Board.SIZE; index++) {
            Position square = Position.fromIndex(index);
            Piece piece = board.at(square);
            if (piece != null) {
                figures.add(new GameView.Figure(square, piece.color(), piece.king()));
            }
        }
        Position forced = game.readForcedSquare();
        List<GameView.Action> allowed = game.getWinner() == null
                ? GameRules.legalMoves(board, game.getTurn(), forced).stream()
                        .map(move -> new GameView.Action(move.from(), move.to())).toList()
                : List.of();
        return new GameView(game.getId(), game.getVersion(), game.whitePlayer(), game.blackPlayer(),
                game.getTurn(), game.getWinner(), forced, List.copyOf(figures), allowed);
    }
}
