package ru.vsu.oop.emceva.domino.model;

import ru.vsu.oop.emceva.domino.logic.Move;

import java.util.Collections;
import java.util.List;

/**
 * Игрок-бот, который делает ходы автоматически.
 */
public class BotPlayer extends Player {

    public BotPlayer(String name) {
        super(name);
    }

    /**
     * Делает простой ход: перебирает костяшки и ставит первую подходящую.
     *
     * @param board текущее поле
     * @return ход или null, если ходов нет
     */
    @Override
    public Move makeMove(Board board) {
        // Делаем копию, чтобы не менять порядок руки извне.
        List<DominoTile> tiles = List.copyOf(hand);
        List<DominoTile> shuffled = new java.util.ArrayList<>(tiles);
        Collections.shuffle(shuffled);

        for (DominoTile tile : shuffled) {
            if (board.canPlaceLeft(tile)) {
                return new Move(tile, Move.Side.LEFT);
            }
            if (board.canPlaceRight(tile)) {
                return new Move(tile, Move.Side.RIGHT);
            }
        }

        return null;
    }
}
