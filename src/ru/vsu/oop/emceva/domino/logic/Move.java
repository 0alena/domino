package ru.vsu.oop.emceva.domino.logic;

import ru.vsu.oop.emceva.domino.model.DominoTile;

/**
 * Класс, описывающий ход в игре домино.
 * Ход состоит из костяшки и стороны поля,
 * на которую эта костяшка кладётся.
 */
public class Move {

    public enum Side {
        /** Левый край цепочки. */
        LEFT,
        /** Правый край цепочки. */
        RIGHT
    }

    /** Костяшка, которую хотят выложить. */
    private final DominoTile tile;

    /** Сторона поля, куда кладётся костяшка. */
    private final Side side;

    public Move(DominoTile tile, Side side) {
        this.tile = tile;
        this.side = side;
    }

    public DominoTile getTile() {
        return tile;
    }

    public Side getSide() {
        return side;
    }
}
