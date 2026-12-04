package br.edu.poo.m0020.ui;

import br.edu.poo.m0020.exception.EntradaEncerradaException;
import br.edu.poo.m0020.exception.ValidacaoException;
import br.edu.poo.m0020.model.TipoObjeto;
import br.edu.poo.m0020.util.Validador;

import java.time.LocalDate;
import java.util.Scanner;
import java.util.function.Function;

/**
 * Leitura validada do teclado. Todo método repete a pergunta até receber um
 * valor válido. Quando há um valor atual (edição), basta apertar Enter para mantê-lo.
 */
public class Entrada {

    private final Scanner scanner;

    public Entrada(Scanner scanner) {
        this.scanner = scanner;
    }

    public String linha(String pergunta) {
        System.out.print(pergunta);
        if (!scanner.hasNextLine()) {
            throw new EntradaEncerradaException();
        }
        return scanner.nextLine();
    }

    public int opcao(String pergunta, int min, int max) {
        while (true) {
            String s = linha(pergunta + ": ").trim();
            try {
                return Validador.inteiro("Opção", s, min, max);
            } catch (ValidacaoException e) {
                System.out.println("  ✖ Opção inválida. Digite um número de " + min + " a " + max + ".");
            }
        }
    }

    public boolean confirmar(String pergunta) {
        while (true) {
            String s = linha(pergunta + " (s/n): ").trim().toLowerCase();
            if (s.equals("s") || s.equals("sim")) {
                return true;
            }
            if (s.equals("n") || s.equals("nao") || s.equals("não")) {
                return false;
            }
            System.out.println("  ✖ Responda com 's' ou 'n'.");
        }
    }

    public String texto(String rotulo, int min, int max, String atual) {
        return repetir(rotulo, atual, s -> s, s -> Validador.texto(rotulo, s, min, max));
    }

    public double decimal(String rotulo, double min, double max, Double atual) {
        return repetir(rotulo, atual, String::valueOf, s -> Validador.decimal(rotulo, s, min, max));
    }

    public int inteiro(String rotulo, int min, int max, Integer atual) {
        return repetir(rotulo, atual, String::valueOf, s -> Validador.inteiro(rotulo, s, min, max));
    }

    public LocalDate data(String rotulo, LocalDate atual) {
        return repetir(rotulo, atual, d -> d.format(Validador.FORMATO_DATA), s -> Validador.data(rotulo, s));
    }

    public TipoObjeto tipo(TipoObjeto atual) {
        TipoObjeto[] tipos = TipoObjeto.values();
        for (int i = 0; i < tipos.length; i++) {
            System.out.println("  " + (i + 1) + ") " + tipos[i].getDescricao());
        }
        return repetir("Tipo do objeto (número ou nome)", atual, TipoObjeto::getDescricao, Validador::tipo);
    }

    /** Texto opcional: Enter pula (ou mantém o atual); "-" apaga o valor. */
    public String textoOpcional(String rotulo, int max, String atual) {
        return repetirOpcional(rotulo, atual, s -> s, s -> Validador.textoOpcional(rotulo, s, max));
    }

    /** Inteiro opcional: Enter pula (ou mantém o atual); "-" apaga o valor. */
    public Integer inteiroOpcional(String rotulo, int min, int max, Integer atual) {
        return repetirOpcional(rotulo, atual, String::valueOf, s -> Validador.inteiro(rotulo, s, min, max));
    }

    private <T> T repetir(String rotulo, T atual, Function<T, String> formatar, Function<String, T> converter) {
        while (true) {
            String dica = atual == null ? "" : " [" + formatar.apply(atual) + "]";
            String s = linha(rotulo + dica + ": ").trim();
            if (s.isEmpty() && atual != null) {
                return atual;
            }
            try {
                return converter.apply(s);
            } catch (ValidacaoException e) {
                System.out.println("  ✖ " + e.getMessage());
            }
        }
    }

    private <T> T repetirOpcional(String rotulo, T atual, Function<T, String> formatar, Function<String, T> converter) {
        while (true) {
            String dica = atual == null
                    ? " (Enter para pular)"
                    : " [" + formatar.apply(atual) + "; '-' remove]";
            String s = linha(rotulo + dica + ": ").trim();
            if (s.isEmpty()) {
                return atual;
            }
            if (s.equals("-")) {
                return null;
            }
            try {
                return converter.apply(s);
            } catch (ValidacaoException e) {
                System.out.println("  ✖ " + e.getMessage());
            }
        }
    }
}
