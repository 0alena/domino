package ru.vsu.oop.emceva.domino.model;
/**
 * Одна костяшка домино.
 * Костяшка состоит из двух чисел от 0 до 6.
 */

public class DominoTile {

    /** Значение на левой половинке костяшки. */
    private final int left;

    /** Значение на правой половинке костяшки. */
    private final int right;

    public DominoTile(int left, int right) {
        this.left = left;
        this.right = right;
    }

    public int getLeft() {
        return left;
    }

    public int getRight() {
        return right;
    }

    /**
     * Проверяет, можно ли присоединить костяшку
     * к указанному числу.
     *
     * @param value число, с которым проверяется совпадение
     * @return true, если хотя бы одна сторона совпадает
     */
    public boolean matches(int value) {
        return left == value || right == value;
    }

    /**
     * Возвращает новую костяшку с перевёрнутыми сторонами.
     *
     * @return перевёрнутая костяшка
     */
    public DominoTile flipped() {
        return new DominoTile(right, left);
    }

    /**
     * Проверяет, является ли костяшка дублем.
     *
     * @return true, если оба значения равны
     */
    public boolean isDouble() {
        return left == right;
    }

    /**
     * Красивый вывод костяшки, например [3|5].
     *
     * @return строка вида [a|b]
     */
    @Override
    public String toString() {
        return "[" + left + "|" + right + "]";
    }
}

