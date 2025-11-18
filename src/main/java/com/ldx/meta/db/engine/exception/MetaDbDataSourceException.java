package com.ldx.meta.db.engine.exception;

public class MetaDbDataSourceException extends RuntimeException {
    public MetaDbDataSourceException(String message) {
        super(message);
    }

    public MetaDbDataSourceException(String message, Throwable cause) {
        super(message, cause);
    }
}