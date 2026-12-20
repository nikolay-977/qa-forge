package ru.playwright.factory.core;

/**
 * Исключение, выбрасываемое фабрикой Page Object при невозможности
 * создать инстанс или инжектировать локаторы.
 */
public class PlaywrightPageFactoryException extends RuntimeException {

    public PlaywrightPageFactoryException(String message, Throwable cause) {
        super(message, cause);
    }

    public PlaywrightPageFactoryException(String message) {
        super(message);
    }
}