package ru.vsu.oop.emceva.domino.model;

import ru.vsu.oop.emceva.domino.logic.Move;

/**
 * Игрок-человек.
 * В интерактивном режиме ход задаётся через Swing UI.
 */
public class HumanPlayer extends Player {

    public HumanPlayer(String name) {
        super(name);
    }

    /**
     * Для человека ход делается кнопками в интерфейсе.
     * Тут возвращаем null.
     *
     * @param board текущее поле
     * @return null
     */
    @Override
    public Move makeMove(Board board) {
        // Ход выполняется через SwingUI.
        return null;
    }
}
