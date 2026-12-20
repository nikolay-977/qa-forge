package ru.playwright.factory.db;

public class DatabaseClientException extends RuntimeException {

    public DatabaseClientException(String message) {
        super(message);
    }

    public DatabaseClientException(String message, Throwable cause) {
        super(message, cause);
    }
}
