package com.banco.back.exception;

public class SaldoInsuficienteException extends BancoException {
    public SaldoInsuficienteException() {
        super("Saldo insuficiente para realizar la operación");
    }
}