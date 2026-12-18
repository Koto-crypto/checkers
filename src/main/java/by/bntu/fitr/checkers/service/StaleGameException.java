package by.bntu.fitr.checkers.service;

/** Сообщает о запросе, сделанном по устаревшей версии позиции. */
public class StaleGameException extends RuntimeException {

    /** Формирует сообщение, подсказывающее, как получить актуальную позицию. */
    public StaleGameException() {
        super("Позиция уже изменилась. Загрузите текущее состояние партии.");
    }
}
