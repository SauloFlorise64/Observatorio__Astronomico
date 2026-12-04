package br.edu.poo.m0020;

import br.edu.poo.m0020.config.Database;
import br.edu.poo.m0020.exception.DaoException;
import br.edu.poo.m0020.exception.EntradaEncerradaException;
import br.edu.poo.m0020.ui.Entrada;
import br.edu.poo.m0020.ui.MenuPrincipal;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Scanner;

/** Ponto de entrada: prepara o banco e abre o menu interativo. */
public class Main {

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        try {
            Database.inicializar();
        } catch (SQLException e) {
            System.err.println("✖ " + DaoException.de(e).getMessage());
            System.exit(1);
        } catch (IllegalStateException e) {
            System.err.println("✖ " + e.getMessage());
            System.exit(1);
        }

        try (Scanner scanner = new Scanner(System.in)) {
            new MenuPrincipal(new Entrada(scanner)).executar();
        } catch (EntradaEncerradaException e) {
            System.out.println("\nEntrada encerrada. Até logo!");
        }
    }
}
