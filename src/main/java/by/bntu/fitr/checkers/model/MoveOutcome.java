package by.bntu.fitr.checkers.model;

/** Результат одного принятого действия и сведения, необходимые для следующего запроса. */
public record MoveOutcome(LegalMove move, Color nextTurn, Position forced, Color winner) {}
