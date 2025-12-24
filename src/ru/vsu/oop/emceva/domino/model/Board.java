package ru.vsu.oop.emceva.domino.model;

import java.util.LinkedList;
import java.util.List;

/**
 * Класс, представляющий игровое поле домино.
 * Хранит цепочку выложенных костяшек.
 */
public class Board {

    /** Цепочка костяшек, выложенных на поле (слева направо). */
    private final LinkedList<DominoTile> tiles = new LinkedList<>();

    /**
     * Проверяет, пусто ли игровое поле.
     *
     * @return true, если на поле нет костяшек
     */
    public boolean isEmpty() {
        return tiles.isEmpty();
    }

    /**
     * Возвращает значение левой открытой стороны поля.
     *
     * @return левое значение
     * @throws IllegalStateException если поле пустое
     */
    public int getLeftValue() {
        if (tiles.isEmpty()) {
            throw new IllegalStateException("Поле пустое");
        }
        return tiles.getFirst().getLeft();
    }

    /**
     * Возвращает значение правой открытой стороны поля.
     *
     * @return правое значение
     * @throws IllegalStateException если поле пустое
     */
    public int getRightValue() {
        if (tiles.isEmpty()) {
            throw new IllegalStateException("Поле пустое");
        }
        return tiles.getLast().getRight();
    }

    /**
     * Проверяет, можно ли положить костяшку слева.
     *
     * @param tile костяшка для проверки
     * @return true, если костяшку можно положить слева
     */
    public boolean canPlaceLeft(DominoTile tile) {
        return isEmpty() || tile.matches(getLeftValue());
    }

    /**
     * Проверяет, можно ли положить костяшку справа.
     *
     * @param tile костяшка для проверки
     * @return true, если костяшку можно положить справа
     */
    public boolean canPlaceRight(DominoTile tile) {
        return isEmpty() || tile.matches(getRightValue());
    }

    /**
     * Кладёт костяшку слева игрового поля.
     * Если необходимо, костяшка переворачивается.
     *
     * @param tile костяшка для добавления
     */
    public void placeLeft(DominoTile tile) {
        if (isEmpty()) {
            tiles.add(tile);
            return;
        }

        if (tile.getRight() == getLeftValue()) {
            tiles.addFirst(tile);
        } else if (tile.getLeft() == getLeftValue()) {
            tiles.addFirst(tile.flipped());
        } else {
            throw new IllegalArgumentException("Костяшку нельзя положить слева");
        }
    }

    /**
     * Кладёт костяшку справа игрового поля.
     * Если необходимо, костяшка переворачивается.
     *
     * @param tile костяшка для добавления
     */
    public void placeRight(DominoTile tile) {
        if (isEmpty()) {
            tiles.add(tile);
            return;
        }

        if (tile.getLeft() == getRightValue()) {
            tiles.addLast(tile);
        } else if (tile.getRight() == getRightValue()) {
            tiles.addLast(tile.flipped());
        } else {
            throw new IllegalArgumentException("Костяшку нельзя положить справа");
        }
    }

    /**
     * Возвращает список всех костяшек на поле.
     *
     * @return список костяшек
     */
    public List<DominoTile> getTiles() {
        return new LinkedList<>(tiles);
    }

    /**
     * Возвращает строку с текущей цепочкой костяшек.
     * Нужна для консольного режима.
     *
     * @return цепочка в виде текста
     */
    @Override
    public String toString() {
        return tiles.toString();
    }
}
