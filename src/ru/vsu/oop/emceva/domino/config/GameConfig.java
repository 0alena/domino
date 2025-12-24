package ru.vsu.oop.emceva.domino.config;


import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Класс для загрузки и хранения настроек игры.
 * Читает значения из файла game.properties.
 */
public class GameConfig {

    /** Имя файла конфигурации, расположенного рядом с проектом. */
    private static final String CONFIG_FILE = "game.properties";

    /** Максимальная длительность партии в секундах. */
    private int maxTimeSeconds;

    /** Максимальное значение на костяшках (6 для стандартного домино). */
    private int maxDominoValue;

    /** Количество костяшек, выдаваемых каждому игроку при старте. */
    private int tilesPerPlayer;

    /** Ширина окна интерфейса (пикселей). */
    private int uiWidth;

    /** Высота окна интерфейса (пикселей). */
    private int uiHeight;

    /** Задержка хода бота в интерактивном режиме (миллисекунд). */
    private int botDelayMs;

    /** Задержка между шагами в режиме наблюдателя (миллисекунд). */
    private int observerStepDelayMs;

    /**
     * Загружает настройки игры из конфигурационного файла.
     */
    public void load() {
        Properties properties = new Properties();

        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            properties.load(fis);

            maxTimeSeconds = Integer.parseInt(
                    properties.getProperty("game.maxTimeSeconds", "300")
            );
            maxDominoValue = Integer.parseInt(
                    properties.getProperty("domino.maxValue", "6")
            );
            tilesPerPlayer = Integer.parseInt(
                    properties.getProperty("game.tilesPerPlayer", "7")
            );

            uiWidth = Integer.parseInt(
                    properties.getProperty("ui.width", "1000")
            );
            uiHeight = Integer.parseInt(
                    properties.getProperty("ui.height", "650")
            );
            botDelayMs = Integer.parseInt(
                    properties.getProperty("ui.botDelayMs", "600")
            );
            observerStepDelayMs = Integer.parseInt(
                    properties.getProperty("observer.stepDelayMs", "400")
            );

        } catch (IOException e) {
            System.out.println("Не удалось загрузить game.properties. Используются значения по умолчанию.");
            maxTimeSeconds = 300;
            maxDominoValue = 6;
            tilesPerPlayer = 7;
            uiWidth = 1000;
            uiHeight = 650;
            botDelayMs = 600;
            observerStepDelayMs = 400;
        }
    }

    public int getMaxTimeSeconds() {
        return maxTimeSeconds;
    }

    public int getMaxDominoValue() {
        return maxDominoValue;
    }

    public int getTilesPerPlayer() {
        return tilesPerPlayer;
    }

    public int getUiWidth() {
        return uiWidth;
    }

    public int getUiHeight() {
        return uiHeight;
    }

    public int getBotDelayMs() {
        return botDelayMs;
    }

    public int getObserverStepDelayMs() {
        return observerStepDelayMs;
    }
}

