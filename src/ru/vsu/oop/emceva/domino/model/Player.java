package ru.vsu.oop.emceva.domino.model;

import ru.vsu.oop.emceva.domino.logic.Move;

import java.util.ArrayList;
import java.util.List;

/**
 * Абстрактный класс игрока в домино.
 */
public abstract class Player {

    /** Имя игрока (для вывода в UI/консоль). */
    protected final String name;

    /** Рука игрока — список доступных костяшек. */
    protected final List<DominoTile> hand = new ArrayList<>();

    protected Player(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<DominoTile> getHand() {
        return hand;
    }

    /**
     * Добавляет костяшку в руку.
     *
     * @param tile костяшка
     */
    public void addTile(DominoTile tile) {
        hand.add(tile);
    }

    /**
     * Удаляет костяшку из руки.
     *
     * @param tile костяшка
     */
    public void removeTile(DominoTile tile) {
        hand.remove(tile);
    }

    /**
     * Проверяет, остались ли у игрока костяшки.
     *
     * @return true, если рука пуста
     */
    public boolean hasNoTiles() {
        return hand.isEmpty();
    }

    /**
     * Делает ход игрока в текущем состоянии.
     *
     * Для бота этот метод возвращает ход автоматически,
     * для человека ход формируется в UI, поэтому в {@link HumanPlayer} он может возвращать null.
     *
     * @param board текущее поле
     * @return ход или null, если игрок пропускает ход
     */
    public abstract Move makeMove(Board board);
}
