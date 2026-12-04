package br.edu.poo.m0020.util;

import br.edu.poo.m0020.exception.ValidacaoException;
import br.edu.poo.m0020.model.TipoObjeto;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Regras de validação reutilizadas pela entrada de dados e pelos serviços. */
public final class Validador {

    public static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final LocalDate DATA_MINIMA = LocalDate.of(1900, 1, 1);

    private Validador() {
    }

    public static String texto(String campo, String valor, int min, int max) {
        String v = valor == null ? "" : valor.trim().replaceAll("\\s+", " ");
        if (v.isEmpty()) {
            throw new ValidacaoException("O campo '" + campo + "' é obrigatório.");
        }
        if (v.length() < min || v.length() > max) {
            throw new ValidacaoException("O campo '" + campo + "' deve ter entre " + min + " e " + max + " caracteres.");
        }
        return v;
    }

    /** Texto opcional: vazio vira null. */
    public static String textoOpcional(String campo, String valor, int max) {
        String v = valor == null ? "" : valor.trim();
        if (v.isEmpty()) {
            return null;
        }
        if (v.length() > max) {
            throw new ValidacaoException("O campo '" + campo + "' deve ter no máximo " + max + " caracteres.");
        }
        return v;
    }

    public static double faixa(String campo, double valor, double min, double max) {
        if (Double.isNaN(valor) || valor < min || valor > max) {
            throw new ValidacaoException("O campo '" + campo + "' deve estar entre " + min + " e " + max + ".");
        }
        return valor;
    }

    public static double decimal(String campo, String valor, double min, double max) {
        double numero;
        try {
            numero = Double.parseDouble(valor.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidacaoException("O campo '" + campo + "' deve ser um número válido (ex.: 12.5).");
        }
        return faixa(campo, numero, min, max);
    }

    public static int inteiro(String campo, String valor, int min, int max) {
        int numero;
        try {
            numero = Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            throw new ValidacaoException("O campo '" + campo + "' deve ser um número inteiro.");
        }
        if (numero < min || numero > max) {
            throw new ValidacaoException("O campo '" + campo + "' deve estar entre " + min + " e " + max + ".");
        }
        return numero;
    }

    /** Aceita datas no formato dd/MM/aaaa, entre 01/01/1900 e hoje. */
    public static LocalDate data(String campo, String valor) {
        LocalDate data;
        try {
            data = LocalDate.parse(valor.trim(), FORMATO_DATA);
        } catch (DateTimeParseException e) {
            throw new ValidacaoException("O campo '" + campo + "' deve ser uma data válida no formato dd/mm/aaaa.");
        }
        return dataNoIntervalo(campo, data);
    }

    public static LocalDate dataNoIntervalo(String campo, LocalDate data) {
        if (data == null) {
            throw new ValidacaoException("O campo '" + campo + "' é obrigatório.");
        }
        if (data.isAfter(LocalDate.now())) {
            throw new ValidacaoException("O campo '" + campo + "' não pode estar no futuro.");
        }
        if (data.isBefore(DATA_MINIMA)) {
            throw new ValidacaoException("O campo '" + campo + "' não pode ser anterior a 01/01/1900.");
        }
        return data;
    }

    /** Aceita o número da lista (1..N) ou o nome do tipo (com ou sem acento). */
    public static TipoObjeto tipo(String valor) {
        String v = valor == null ? "" : valor.trim();
        TipoObjeto[] tipos = TipoObjeto.values();
        try {
            int indice = Integer.parseInt(v);
            if (indice >= 1 && indice <= tipos.length) {
                return tipos[indice - 1];
            }
        } catch (NumberFormatException ignorado) {
            // não era número; tenta pelo nome
        }
        String alvo = semAcento(v);
        for (TipoObjeto t : tipos) {
            if (semAcento(t.getDescricao()).equalsIgnoreCase(alvo) || t.name().equalsIgnoreCase(alvo)) {
                return t;
            }
        }
        throw new ValidacaoException("Tipo inválido. Escolha um número de 1 a " + tipos.length + " ou o nome do tipo.");
    }

    private static String semAcento(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
