package br.edu.poo.m0020.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Leitor simples de arquivo .env (CHAVE=valor).
 * Procura ".env" na pasta de execução; se não existir, usa ".env.example".
 * Variáveis de ambiente do sistema, quando definidas, têm prioridade.
 */
public final class Env {

    private static final Map<String, String> VALORES = new HashMap<>();

    static {
        carregar();
    }

    private Env() {
    }

    private static void carregar() {
        Path arquivo = Path.of(".env");
        if (!Files.exists(arquivo)) {
            arquivo = Path.of(".env.example");
        }
        if (!Files.exists(arquivo)) {
            return;
        }
        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            boolean primeira = true;
            while ((linha = leitor.readLine()) != null) {
                if (primeira && linha.startsWith("﻿")) {
                    linha = linha.substring(1);
                }
                primeira = false;
                linha = linha.trim();
                if (linha.isEmpty() || linha.startsWith("#")) {
                    continue;
                }
                int igual = linha.indexOf('=');
                if (igual <= 0) {
                    continue;
                }
                String chave = linha.substring(0, igual).trim();
                String valor = linha.substring(igual + 1).trim();
                if (valor.length() >= 2
                        && ((valor.startsWith("\"") && valor.endsWith("\""))
                        || (valor.startsWith("'") && valor.endsWith("'")))) {
                    valor = valor.substring(1, valor.length() - 1);
                }
                VALORES.put(chave, valor);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível ler o arquivo " + arquivo + ": " + e.getMessage(), e);
        }
    }

    /** Retorna o valor da chave ou o padrão se ela não existir. */
    public static String obter(String chave, String padrao) {
        String sistema = System.getenv(chave);
        if (sistema != null && !sistema.isBlank()) {
            return sistema;
        }
        String valor = VALORES.get(chave);
        return valor != null ? valor : padrao;
    }

    /** Retorna o valor da chave ou lança erro explicando que ela está faltando. */
    public static String obrigatorio(String chave) {
        String valor = obter(chave, null);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("A configuração '" + chave + "' não foi encontrada no arquivo .env.");
        }
        return valor;
    }
}
