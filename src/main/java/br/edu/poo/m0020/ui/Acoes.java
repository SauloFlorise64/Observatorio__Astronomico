package br.edu.poo.m0020.ui;

import br.edu.poo.m0020.exception.ApiException;
import br.edu.poo.m0020.exception.DaoException;
import br.edu.poo.m0020.exception.ValidacaoException;

/** Executa uma ação de menu mostrando erros de forma amigável, sem derrubar o programa. */
final class Acoes {

    private Acoes() {
    }

    static void executar(Runnable acao) {
        try {
            acao.run();
        } catch (ValidacaoException | DaoException | ApiException e) {
            System.out.println("  ✖ " + e.getMessage());
        }
    }
}
