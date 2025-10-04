package com.banco.back.exception;

public class CuentaNoEncontradaException extends BancoException {
    public CuentaNoEncontradaException(String accountNumber) {
        super("Cuenta no encontrada: " + accountNumber);
    }
}