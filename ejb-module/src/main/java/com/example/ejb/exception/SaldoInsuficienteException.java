package com.example.ejb.exception;

/**
 * Exceção lançada quando não há saldo suficiente para realizar uma transferência.
 */
public class SaldoInsuficienteException extends RuntimeException {

    public SaldoInsuficienteException(String message) {
        super(message);
    }

    public SaldoInsuficienteException(String message, Throwable cause) {
        super(message, cause);
    }
}

