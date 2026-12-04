package br.edu.poo.m0020.exception;

/** Dado inválido informado pelo usuário ou registro inexistente. */
public class ValidacaoException extends RuntimeException {

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
