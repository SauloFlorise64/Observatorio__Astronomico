package br.edu.poo.m0020.exception;

/** Falha ao consultar a API externa. */
public class ApiException extends RuntimeException {

    public ApiException(String mensagem) {
        super(mensagem);
    }

    public ApiException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
