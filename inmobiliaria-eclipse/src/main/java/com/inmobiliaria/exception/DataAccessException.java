package com.inmobiliaria.exception;

public class DataAccessException extends RuntimeException {
    public DataAccessException(String msg) { super(msg); }
    public DataAccessException(Exception e) { super(e); }
    public DataAccessException(String msg, Exception e) { super(msg, e); }
}
