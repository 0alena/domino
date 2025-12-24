package ru.vsu.oop.emceva.domino.logic;

import ru.vsu.oop.emceva.domino.model.DominoTile;

import java.util.ArrayList;
import java.util.List;

/**
 * Класс для генерации набора костяшек домино.
 * Создаёт полный набор домино с заданным максимальным значением.
 */
public class DominoSetGenerator {

    /**
     * Генерирует полный набор костяшек домино.
     *
     * @param maxValue максимальное значение на костяшке (обычно 6)
     * @return список всех костяшек домино
     */
    public List<DominoTile> generateSet(int maxValue) {
        List<DominoTile> set = new ArrayList<>();

        for (int i = 0; i <= maxValue; i++) {
            for (int j = i; j <= maxValue; j++) {
                set.add(new DominoTile(i, j));
            }
        }

        return set;
    }
}

