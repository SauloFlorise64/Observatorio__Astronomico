package br.edu.poo.m0020.exception;

/** Lançada quando o teclado/entrada padrão é fechado (Ctrl+D / Ctrl+Z). */
public class EntradaEncerradaException extends RuntimeException {

    public EntradaEncerradaException() {
        super("Entrada encerrada.");
    }
}
