package ru.vsu.oop.emceva.domino.app;

import ru.vsu.oop.emceva.domino.game.GameMode;
import ru.vsu.oop.emceva.domino.game.StartPlayer;

/**
 * Параметры запуска приложения.
 * Содержит выбранный режим игры и дополнительные параметры для старта.
 */
public class StartOptions {

    /** Выбранный режим игры. */
    private final GameMode mode;

    /** Кто делает первый ход в интерактивном режиме. */
    private final StartPlayer startPlayer;

    /**
     * Создаёт параметры запуска.
     *
     * @param mode режим игры
     * @param startPlayer выбор первого игрока (если аргументы не указаны, задаётся {@link StartPlayer#RANDOM})
     */
    public StartOptions(GameMode mode, StartPlayer startPlayer) {
        this.mode = mode;
        this.startPlayer = startPlayer;
    }

    /**
     * Возвращает выбранный режим игры.
     *
     * @return режим
     */
    public GameMode getMode() {
        return mode;
    }

    /**
     * Возвращает параметр первого хода.
     *
     * @return кто ходит первым
     */
    public StartPlayer getStartPlayer() {
        return startPlayer;
    }
}
