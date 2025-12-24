package ru.vsu.oop.emceva.domino.logic;

import ru.vsu.oop.emceva.domino.model.Board;
import ru.vsu.oop.emceva.domino.model.DominoTile;

/**
 * Класс, отвечающий за проверку корректности хода.
 * Используется для предотвращения некорректных действий игрока.
 */
public class MoveValidator {

    /**
     * Проверяет, является ли ход допустимым для текущего состояния поля.
     *
     * @param board текущее игровое поле
     * @param move  ход, который необходимо проверить
     * @return true, если ход допустим
     */
    public boolean isValidMove(Board board, Move move) {
        DominoTile tile = move.getTile();

        if (board.isEmpty()) {
            return true;
        }

        if (move.getSide() == Move.Side.LEFT) {
            return board.canPlaceLeft(tile);
        } else {
            return board.canPlaceRight(tile);
        }
    }
}

