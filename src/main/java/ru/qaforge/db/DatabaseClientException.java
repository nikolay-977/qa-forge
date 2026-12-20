package ru.qaforge.db;

public class DatabaseClientException extends RuntimeException {

    public DatabaseClientException(String message) {
        super(message);
    }

    public DatabaseClientException(String message, Throwable cause) {
        super(message, cause);
    }
}
