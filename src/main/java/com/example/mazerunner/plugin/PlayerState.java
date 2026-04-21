package ru.mazerunner.plugin;

public enum PlayerState {
    NONE,           // Обычное состояние (в доме или вне игры)
    IN_HOUSE,       // Игрок в доме, читает записку
    IN_MAZE,        // Игрок проходит лабиринт
    IN_CAVE,        // Игрок во втором испытании (пол - лава)
    COMPLETED       // Игрок завершил оба испытания
}
