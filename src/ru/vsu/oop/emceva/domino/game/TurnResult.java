package ru.vsu.oop.emceva.domino.game;

/**
 * Результат выполнения одного хода в игре.
 * Используется, чтобы UI/консоль могли показать сообщение и понять,
 * был ли шаг принят.
 */
public class TurnResult {

    /** Успешно ли выполнен шаг. */
    private final boolean success;

    /** Сообщение для пользователя. */
    private final String message;

    private TurnResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    /**
     * Создаёт успешный результат.
     *
     * @param message сообщение
     * @return результат
     */
    public static TurnResult ok(String message) {
        return new TurnResult(true, message);
    }

    /**
     * Создаёт результат с ошибкой.
     *
     * @param message сообщение
     * @return результат
     */
    public static TurnResult fail(String message) {
        return new TurnResult(false, message);
    }

    /**
     * Возвращает, успешен ли шаг.
     *
     * @return true, если успех
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Возвращает сообщение.
     *
     * @return сообщение
     */
    public String getMessage() {
        return message;
    }
}
