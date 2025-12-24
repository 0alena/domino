package ru.vsu.oop.emceva.domino.game;

import ru.vsu.oop.emceva.domino.app.StartOptions;
import ru.vsu.oop.emceva.domino.config.GameConfig;
import ru.vsu.oop.emceva.domino.model.BotPlayer;
import ru.vsu.oop.emceva.domino.model.HumanPlayer;
import ru.vsu.oop.emceva.domino.model.Player;
import ru.vsu.oop.emceva.domino.ui.SwingUI;

import javax.swing.SwingUtilities;

/**
 * Уровень приложения: отвечает за запуск игры в выбранном режиме.
 */
public class Game {

    /** Параметры запуска приложения (режим + аргументы). */
    private final StartOptions startOptions;

    /** Конфигурация игры. */
    private final GameConfig config;

    /** Игровая сессия, содержащая логику и состояние партии. */
    private final GameSession session = new GameSession();

    /** UI для интерактивного режима (Swing). */
    private SwingUI swingUI;

    /**
     * Создаёт объект игры.
     *
     * @param startOptions параметры запуска
     * @param config       конфигурация
     */
    public Game(StartOptions startOptions, GameConfig config) {
        this.startOptions = startOptions;
        this.config = config;
    }

    /**
     * Запускает игру в соответствии с параметрами.
     */
    public void start() {
        if (startOptions.getMode() == GameMode.INTERACTIVE) {
            startInteractiveMode();
        } else {
            startObserverMode();
        }
    }

    /**
     * Запускает интерактивный режим: человек против бота + Swing UI.
     */
    private void startInteractiveMode() {
        Player human = new HumanPlayer("Игрок");
        Player bot = new BotPlayer("Бот");

        session.initInteractive(human, bot, config, startOptions.getStartPlayer());

        SwingUtilities.invokeLater(() -> {
            swingUI = new SwingUI(session, config);
            swingUI.show();
        });
    }

    /**
     * Запускает режим наблюдателя: бот против бота в консоли.
     */
    private void startObserverMode() {
        System.out.println("Режим наблюдателя запущен. Бот играет сам с собой.");

        Player botA = new BotPlayer("Бот A");
        Player botB = new BotPlayer("Бот B");

        session.initObserver(botA, botB, config);

        // Простой вывод в консоль. UI здесь не требуется.
        while (!session.isFinished()) {
            TurnResult step = session.stepObserver();

            // Даже если шаг неуспешен, игра не должна падать.
            System.out.println(step.getMessage());
            System.out.println("Поле: " + session.getBoard());
            System.out.println("Базар: " + session.getStockSize());
            System.out.println("Осталось времени: " + session.getRemainingSeconds() + "с");
            System.out.println("---");

            try {
                Thread.sleep(Math.max(0, config.getObserverStepDelayMs()));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        System.out.println(session.getResultMessage());
    }
}
