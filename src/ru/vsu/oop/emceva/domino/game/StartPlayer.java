package ru.vsu.oop.emceva.domino.game;

/**
 * Варианты выбора первого хода в партии.
 */
public enum StartPlayer {

    /** Первый ход делает человек. */
    PLAYER,

    /** Первый ход делает бот. */
    BOT,

    /** Первый ход выбирается случайно. */
    RANDOM
}
