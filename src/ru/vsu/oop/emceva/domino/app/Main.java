package ru.vsu.oop.emceva.domino.app;

import ru.vsu.oop.emceva.domino.config.GameConfig;
import ru.vsu.oop.emceva.domino.game.Game;
import ru.vsu.oop.emceva.domino.ui.ConsoleUI;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;

/**
 * Точка входа в приложение.
 * Отвечает за запуск игры и выбор режима.
 */
public class Main {

    public static void main(String[] args) {

        ConsoleUI ui = new ConsoleUI();
        StartOptions startOptions = ui.readStartOptions();

        GameConfig config = new GameConfig();
        config.load();

        Game game = new Game(startOptions, config);
        game.start();
    }

}
