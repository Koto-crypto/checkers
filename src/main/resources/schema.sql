-- Профиль хранит отображаемое имя участника локальной партии.
CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    display_name VARCHAR(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Индексы поля кодируются числами 0–63. Версия используется JPA для контроля обновлений.
CREATE TABLE IF NOT EXISTS games (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    white_user_id BIGINT NOT NULL,
    black_user_id BIGINT NOT NULL,
    board_state VARCHAR(64) NOT NULL,
    turn_color VARCHAR(5) NOT NULL,
    forced_square INT,
    winner_color VARCHAR(5),
    version BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_games_white FOREIGN KEY (white_user_id) REFERENCES users (id),
    CONSTRAINT fk_games_black FOREIGN KEY (black_user_id) REFERENCES users (id),
    CONSTRAINT ck_games_board_length CHECK (CHAR_LENGTH(board_state) = 64),
    CONSTRAINT ck_games_turn CHECK (turn_color IN ('WHITE', 'BLACK')),
    CONSTRAINT ck_games_winner CHECK (winner_color IN ('WHITE', 'BLACK')),
    CONSTRAINT ck_games_forced CHECK (forced_square BETWEEN 0 AND 63),
    CONSTRAINT ck_games_finished CHECK (winner_color IS NULL OR forced_square IS NULL)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Запись соответствует одному принятому шагу или прыжку.
CREATE TABLE IF NOT EXISTS moves (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    game_id BIGINT NOT NULL,
    position_version BIGINT NOT NULL,
    move_color VARCHAR(5) NOT NULL,
    from_square INT NOT NULL,
    to_square INT NOT NULL,
    captured_square INT,
    CONSTRAINT fk_moves_game FOREIGN KEY (game_id) REFERENCES games (id),
    CONSTRAINT uq_moves_game_version UNIQUE (game_id, position_version),
    CONSTRAINT ck_moves_color CHECK (move_color IN ('WHITE', 'BLACK')),
    CONSTRAINT ck_moves_from CHECK (from_square BETWEEN 0 AND 63),
    CONSTRAINT ck_moves_to CHECK (to_square BETWEEN 0 AND 63),
    CONSTRAINT ck_moves_captured CHECK (captured_square BETWEEN 0 AND 63)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
