package com.ldx.meta.db.engine.exception;

import lombok.Getter;

import java.util.List;

@Getter
public class MetaDbEngineException extends RuntimeException {
    private final List<String> executedSqlList;

    public MetaDbEngineException(String message) {
        super(message);
        this.executedSqlList = null;
    }


    public MetaDbEngineException(String message, List<String> executedSqls) {
        super(message);
        this.executedSqlList = executedSqls;
    }

    public MetaDbEngineException(String message, Throwable cause, List<String> executedSqls) {
        super(message, cause);
        this.executedSqlList = executedSqls;
    }
}