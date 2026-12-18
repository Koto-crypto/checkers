package by.bntu.fitr.checkers.model;

/** Проверенное действие. При обычном перемещении клетка снятой фигуры отсутствует. */
public record LegalMove(Position from, Position to, Position captured) {}
