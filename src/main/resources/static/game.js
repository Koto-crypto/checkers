"use strict";

const SIZE = 8;
const LAST_GAME_KEY = "checkers.lastGame";
const board = document.querySelector("#board");
const ctx = board.getContext("2d");
const turnText = document.querySelector("#turn");
const gameId = document.querySelector("#game-id");
const feedback = document.querySelector("#feedback");
const newForm = document.querySelector("#new-game");
const openForm = document.querySelector("#open-game");
const openId = document.querySelector("#open-id");
const buttons = document.querySelectorAll("form button");

let state = null;
let selected = null;
let cursor = { row: 5, col: 0 };
let keyboardFocus = false;
let busy = false;
let needsReload = false;

/** Выполняет HTTP-запрос и использует строку message из ответа при ошибке. */
async function request(path, body) {
    const options = { cache: "no-store" };
    if (body !== undefined) {
        options.method = "POST";
        options.headers = { "Content-Type": "application/json" };
        options.body = JSON.stringify(body);
    }
    const response = await fetch(path, options);
    const data = await response.json().catch(() => null);
    if (!response.ok || data === null) {
        const error = new Error(data?.message || "Не удалось получить ответ приложения.");
        error.status = response.status;
        throw error;
    }
    return data;
}

/** Сравнивает координаты клеток. Пустые значения обозначают отсутствие выбора. */
function sameSquare(left, right) {
    return Boolean(left && right && left.row === right.row && left.col === right.col);
}

/** Переключает блокировку запросов и сообщает о ней вспомогательным технологиям. */
function setBusy(value) {
    busy = value;
    buttons.forEach(button => { button.disabled = value; });
    board.setAttribute("aria-busy", String(value));
}

/** Выводит сообщение обычным текстом, сохраняя безопасное отображение имён и ошибок. */
function showMessage(text = "", error = false) {
    feedback.textContent = text;
    feedback.classList.toggle("error", error);
}

/** Возвращает русскую подпись стороны. */
function sideName(color) {
    return color === "WHITE" ? "Белые" : "Чёрные";
}

/** Получает отображаемое имя участника по цвету. */
function playerName(color) {
    return (color === "WHITE" ? state.white : state.black).name;
}

/** Переносит подтверждённое сервером состояние в интерфейс и запоминает номер партии. */
function showState(next) {
    state = next;
    selected = state.forced;
    needsReload = false;
    gameId.textContent = "Партия №" + state.id;
    openId.value = state.id;
    try {
        localStorage.setItem(LAST_GAME_KEY, String(state.id));
    } catch (error) {
        // При запрете хранилища сохранённую партию по-прежнему можно открыть по номеру.
    }
    if (state.winner) {
        turnText.textContent = "Победа: " + sideName(state.winner) + " · " + playerName(state.winner);
    } else {
        const instruction = state.forced ? " · продолжите взятие" : "";
        turnText.textContent = "Ход: " + sideName(state.turn) + " · " + playerName(state.turn) + instruction;
    }
    draw();
}

/** Отрисовывает позицию, выбор клетки и допустимые назначения от сервера. */
function draw() {
    const cell = board.width / SIZE;
    for (let row = 0; row < SIZE; row++) {
        for (let col = 0; col < SIZE; col++) {
            ctx.fillStyle = (row + col) % 2 === 0 ? "#e8dfc7" : "#4a6b58";
            ctx.fillRect(col * cell, row * cell, cell, cell);
        }
    }

    for (const item of state?.pieces ?? []) {
        drawPiece(item, cell);
    }
    if (selected) {
        outline(selected, cell, "#ffda77");
        for (const move of state.legalMoves) {
            if (sameSquare(move.from, selected)) {
                circle((move.to.col + .5) * cell, (move.to.row + .5) * cell, cell * .12, "#ffe4a2");
            }
        }
    }
    if (keyboardFocus) {
        outline(cursor, cell, "#181f1a", 8);
        outline(cursor, cell, "#fffefa", 8, 2);
    }
}

/** Рисует окружность в указанной точке холста. */
function circle(x, y, radius, fill) {
    ctx.beginPath();
    ctx.arc(x, y, radius, 0, 2 * Math.PI);
    ctx.fillStyle = fill;
    ctx.fill();
}

/** Рисует шашку с контуром и буквенным знаком «Д» для дамки. */
function drawPiece(item, cell) {
    const x = (item.square.col + .5) * cell;
    const y = (item.square.row + .5) * cell;
    const white = item.color === "WHITE";
    circle(x, y, cell * .38, white ? "#bdab83" : "#111914");
    circle(x, y, cell * .33, white ? "#fff8e2" : "#26382e");
    if (item.king) {
        ctx.font = "bold " + cell * .36 + "px Arial";
        ctx.textAlign = "center";
        ctx.textBaseline = "middle";
        ctx.fillStyle = white ? "#26382e" : "#fff8e2";
        ctx.fillText("Д", x, y + 1);
    }
}

/** Рисует рамку клавиатурного фокуса или выбранной фигуры внутри клетки. */
function outline(square, cell, color, inset = 3, width = 4) {
    ctx.strokeStyle = color;
    ctx.lineWidth = width;
    ctx.strokeRect(square.col * cell + inset, square.row * cell + inset, cell - 2 * inset, cell - 2 * inset);
}

/** Обрабатывает выбор фигуры, переключение выбора и отправку действия. */
function choose(square) {
    if (!state || busy || state.winner || needsReload) {
        return;
    }
    const piece = state.pieces.find(item => sameSquare(item.square, square));
    if (piece?.color === state.turn) {
        if (state.forced && !sameSquare(state.forced, square)) {
            showMessage("Продолжите взятие выделенной фигурой.", true);
            return;
        }
        selected = square;
        const canMove = state.legalMoves.some(move => sameSquare(move.from, square));
        showMessage(canMove ? "" : "У этой фигуры сейчас нет допустимого действия.", !canMove);
        draw();
    } else if (selected) {
        submitMove(selected, square);
    } else {
        showMessage("Сначала выберите фигуру ходящей стороны.", true);
    }
}

/** Отправляет действие и перечитывает состояние при конфликте или неизвестном результате. */
async function submitMove(from, to) {
    const id = state.id;
    setBusy(true);
    showMessage();
    try {
        showState(await request("/api/games/" + id + "/moves", { version: state.version, from, to }));
    } catch (error) {
        if (error.status === 409 || !error.status || error.status >= 500 || error.status === 200) {
            needsReload = true;
            try {
                showState(await request("/api/games/" + id));
                showMessage("Состояние партии обновлено. Проверьте доску перед следующим действием.");
            } catch (reloadError) {
                showMessage("Состояние не получено. Откройте эту партию по её номеру перед следующим ходом.", true);
            }
        } else {
            showMessage(error.message, true);
        }
    } finally {
        setBusy(false);
    }
}

/** Обрабатывает создание и открытие партии через единую индикацию ожидания. */
async function loadGame(path, body) {
    if (busy) {
        return;
    }
    setBusy(true);
    showMessage();
    try {
        showState(await request(path, body));
    } catch (error) {
        showMessage(error.status ? error.message : "Сервер недоступен. Повторите попытку позже.", true);
    } finally {
        setBusy(false);
    }
}

/** Преобразует положение мыши на странице в координаты логической клетки. */
function onBoardClick(event) {
    const rect = board.getBoundingClientRect();
    const row = Math.floor((event.clientY - rect.top) * SIZE / rect.height);
    const col = Math.floor((event.clientX - rect.left) * SIZE / rect.width);
    if (row >= 0 && row < SIZE && col >= 0 && col < SIZE) {
        keyboardFocus = false;
        cursor = { row, col };
        draw();
        choose(cursor);
    }
}

/** Перемещает рамку стрелками и применяет выбранную клетку по Enter или пробелу. */
function onBoardKey(event) {
    const directions = { ArrowUp: [-1, 0], ArrowDown: [1, 0], ArrowLeft: [0, -1], ArrowRight: [0, 1] };
    if (event.key === "Enter" || event.key === " ") {
        event.preventDefault();
        choose(cursor);
    } else if (Object.hasOwn(directions, event.key)) {
        event.preventDefault();
        const [dy, dx] = directions[event.key];
        cursor = {
            row: Math.max(0, Math.min(SIZE - 1, cursor.row + dy)),
            col: Math.max(0, Math.min(SIZE - 1, cursor.col + dx))
        };
        keyboardFocus = true;
        draw();
    }
}

/** Читает имена из формы и запрашивает новую партию. */
function onCreate(event) {
    event.preventDefault();
    const whiteName = newForm.elements.whiteName.value.trim();
    const blackName = newForm.elements.blackName.value.trim();
    if ([whiteName, blackName].some(name => !name || [...name].length > 50)) {
        showMessage("Укажите для каждой стороны имя длиной от 1 до 50 символов.", true);
        return;
    }
    loadGame("/api/games", { whiteName, blackName });
}

/** Проверяет номер партии и загружает её сохранённую позицию. */
function onOpen(event) {
    event.preventDefault();
    const id = openId.value.trim();
    if (!/^\d+$/.test(id) || !Number.isSafeInteger(Number(id)) || Number(id) < 1) {
        showMessage("Введите положительный номер партии.", true);
        return;
    }
    loadGame("/api/games/" + id);
}

/** Включает рамку при входе в область игры с клавиатуры. */
function onFocus() {
    keyboardFocus = board.matches(":focus-visible");
    draw();
}

/** Убирает рамку клавиатуры после выхода из области доски. */
function onBlur() {
    keyboardFocus = false;
    draw();
}

/** Подключает обработчики и восстанавливает последнюю открытую партию. */
function init() {
    board.addEventListener("click", onBoardClick);
    board.addEventListener("keydown", onBoardKey);
    board.addEventListener("focus", onFocus);
    board.addEventListener("blur", onBlur);
    newForm.addEventListener("submit", onCreate);
    openForm.addEventListener("submit", onOpen);
    draw();
    try {
        const lastGame = localStorage.getItem(LAST_GAME_KEY);
        if (lastGame && /^\d+$/.test(lastGame)) {
            loadGame("/api/games/" + lastGame);
        }
    } catch (error) {
        // Без локального хранилища интерфейс открывается на пустой доске.
    }
}

init();
