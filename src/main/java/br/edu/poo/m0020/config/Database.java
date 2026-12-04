package br.edu.poo.m0020.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Acesso ao MySQL via JDBC. Cada operação abre uma conexão própria em um
 * try-with-resources, garantindo que ela seja sempre fechada.
 */
public final class Database {

    private static final String DDL_OBSERVATORIO = """
            CREATE TABLE IF NOT EXISTS observatorio (
                id         INT AUTO_INCREMENT PRIMARY KEY,
                nome       VARCHAR(100)  NOT NULL,
                cidade     VARCHAR(100)  NOT NULL,
                pais       VARCHAR(60)   NOT NULL,
                latitude   DECIMAL(9, 6) NOT NULL,
                longitude  DECIMAL(9, 6) NOT NULL,
                altitude_m INT           NOT NULL DEFAULT 0,
                UNIQUE KEY uk_observatorio_nome_cidade (nome, cidade)
            ) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4
            """;

    private static final String DDL_OBSERVACAO = """
            CREATE TABLE IF NOT EXISTS observacao (
                id               INT AUTO_INCREMENT PRIMARY KEY,
                observatorio_id  INT           NOT NULL,
                objeto           VARCHAR(100)  NOT NULL,
                tipo             VARCHAR(20)   NOT NULL,
                data_observacao  DATE          NOT NULL,
                magnitude        DECIMAL(5, 2) NOT NULL,
                notas            VARCHAR(500)  NULL,
                cobertura_nuvens INT           NULL,
                temperatura_c    DECIMAL(5, 2) NULL,
                CONSTRAINT fk_observacao_observatorio
                    FOREIGN KEY (observatorio_id) REFERENCES observatorio (id)
                    ON DELETE CASCADE
            ) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4
            """;

    private Database() {
    }

    private static String url() {
        String host = Env.obter("DB_HOST", "localhost");
        String porta = Env.obter("DB_PORT", "3306");
        String banco = Env.obrigatorio("DB_NAME");
        return "jdbc:mysql://" + host + ":" + porta + "/" + banco
                + "?createDatabaseIfNotExist=true"
                + "&allowPublicKeyRetrieval=true"
                + "&useUnicode=true&characterEncoding=UTF-8"
                + "&serverTimezone=UTC";
    }

    /** Abre uma nova conexão. Quem chamar deve fechá-la (try-with-resources). */
    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(url(), Env.obrigatorio("DB_USER"), Env.obter("DB_PASSWORD", ""));
    }

    /** Cria o banco (se preciso) e as tabelas na primeira execução. */
    public static void inicializar() throws SQLException {
        try (Connection conexao = conectar(); Statement comando = conexao.createStatement()) {
            comando.execute(DDL_OBSERVATORIO);
            comando.execute(DDL_OBSERVACAO);
        }
    }
}
