package ru.vsu.oop.emceva.domino.ui;

import ru.vsu.oop.emceva.domino.app.StartOptions;
import ru.vsu.oop.emceva.domino.game.GameMode;
import ru.vsu.oop.emceva.domino.game.StartPlayer;

import java.util.Locale;
import java.util.Scanner;
import java.nio.charset.StandardCharsets;

/**
 * Читает из консоли, как запускать игру.
 * Есть две команды: "Хочу играть!" и "Я наблюдатель".
 */
public class ConsoleUI {

    /** Сканер для чтения команд из консоли. */
    private final Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8.name());

    /**
     * Считывает команду запуска и возвращает параметры старта.
     *
     * Поддерживаемые аргументы для интерактивного режима:
     *
     *     first=player — начинает игрок
     *     first=bot — начинает бот
     *     first=random — случайный выбор (по умолчанию)
     *
     *
     * @return параметры запуска приложения
     */
    public StartOptions readStartOptions() {
        System.out.println("Введите команду запуска:");
        System.out.println("  Хочу играть! [first=player|bot|random]");
        System.out.println("  Я наблюдатель");

        String line = scanner.nextLine();
        line = normalize(line);

        if (line.startsWith(normalize("Хочу играть!"))) {
            StartPlayer startPlayer = parseStartPlayer(line);
            return new StartOptions(GameMode.INTERACTIVE, startPlayer);
        }

        if (line.equals(normalize("Я наблюдатель"))) {
            return new StartOptions(GameMode.OBSERVER, StartPlayer.RANDOM);
        }

        System.out.println("Неверная команда. Запускаю режим наблюдателя.");
        return new StartOptions(GameMode.OBSERVER, StartPlayer.RANDOM);
    }

    /**
     * Нормализует строку для упрощения парсинга:
     * приводит к нижнему регистру, заменяет неразрывные пробелы и убирает лишние пробелы.
     *
     * @param s исходная строка
     * @return нормализованная строка
     */
    private String normalize(String s) {
        if (s == null) {
            return "";
        }
        return s
                .replace('\u00A0', ' ')
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    /**
     * Парсит аргумент, определяющий, кто ходит первым.
     *
     * @param line нормализованная строка команды
     * @return выбранный вариант или {@link StartPlayer#RANDOM}, если аргумент не задан/не распознан
     */
    private StartPlayer parseStartPlayer(String line) {
        String[] parts = line.split("\\s+");
        for (String p : parts) {
            if (!p.contains("first=")) {
                continue;
            }
            String value = p.substring(p.indexOf('=') + 1);
            return switch (value) {
                case "player", "me", "human" -> StartPlayer.PLAYER;
                case "bot", "ai" -> StartPlayer.BOT;
                default -> StartPlayer.RANDOM;
            };
        }
        return StartPlayer.RANDOM;
    }
}
