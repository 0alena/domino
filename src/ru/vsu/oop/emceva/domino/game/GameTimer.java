package ru.vsu.oop.emceva.domino.game;

/**
 * Таймер партии.
 * Принудительно завершает игру через заданный лимит времени.
 */
public class GameTimer {

    /** Лимит времени партии в миллисекундах. */
    private final long maxTimeMs;

    /** Момент старта партии. */
    private long startTimeMs;

    /**
     * Создаёт таймер с заданным лимитом времени.
     *
     * @param maxTimeSeconds лимит времени в секундах
     */
    public GameTimer(int maxTimeSeconds) {
        this.maxTimeMs = Math.max(1, maxTimeSeconds) * 1000L;
    }

    /**
     * Запускает отсчёт времени.
     */
    public void start() {
        startTimeMs = System.currentTimeMillis();
    }

    /**
     * Возвращает, сколько миллисекунд прошло с момента старта.
     *
     * @return прошедшее время (миллисекунд)
     */
    public long getElapsedMs() {
        if (startTimeMs == 0) {
            return 0;
        }
        return Math.max(0, System.currentTimeMillis() - startTimeMs);
    }

    /**
     * Возвращает, сколько миллисекунд осталось до конца лимита.
     *
     * @return оставшееся время (миллисекунд)
     */
    public long getRemainingMs() {
        return Math.max(0, maxTimeMs - getElapsedMs());
    }

    /**
     * Проверяет, истекло ли время партии.
     *
     * @return true, если лимит времени превышен
     */
    public boolean isTimeOver() {
        return getElapsedMs() >= maxTimeMs;
    }
}
