package com.banco.back.exception;

public class BancoException extends RuntimeException {
    public BancoException(String message) {
        super(message);
    }
}