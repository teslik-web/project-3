package ru.mazerunner.plugin;

public enum PlayerState {
    NONE,
    IN_HOUSE,
    IN_MAZE,
    IN_CAVE,
    IN_VICTORY,   // в комнате победы, ждёт открытия сундука
    COMPLETED
}
