package br.edu.poo.m0020.exception;

import java.sql.SQLException;

/** Erro de acesso ao banco, já com mensagem amigável. */
public class DaoException extends RuntimeException {

    public DaoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    /** Converte uma SQLException em uma mensagem compreensível. */
    public static DaoException de(SQLException e) {
        String estado = e.getSQLState() == null ? "" : e.getSQLState();
        String mensagem;
        if (e.getErrorCode() == 1062) {
            mensagem = "Registro duplicado: já existe um item com esses dados.";
        } else if (e.getErrorCode() == 1452) {
            mensagem = "O observatório informado não existe.";
        } else if (estado.startsWith("08")) {
            mensagem = "Não foi possível conectar ao MySQL. Verifique se o servidor está ligado "
                    + "e se o arquivo .env está correto.";
        } else if (e.getErrorCode() == 1045) {
            mensagem = "Acesso negado ao MySQL. Confira DB_USER e DB_PASSWORD no arquivo .env.";
        } else {
            mensagem = "Erro no banco de dados: " + e.getMessage();
        }
        return new DaoException(mensagem, e);
    }
}
