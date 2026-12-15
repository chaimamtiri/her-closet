package com.hercloset.exception;

/**
 * Represents an error occurring during
 * wardrobe data storage or retrieval.
 */
public class StorageException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates a storage exception with a message.
     *
     * @param message the error description
     */
    public StorageException(String message) {
        super(message);
    }

    /**
     * Creates a storage exception with a message
     * and the original cause.
     *
     * @param message the error description
     * @param cause the original exception
     */
    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}