package main.java.com.saudeplus.banco;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gerencia a conexao com o banco de dados PostgreSQL via JDBC nativo.
 * Ajuste URL, USUARIO e SENHA conforme seu ambiente.
 * Use ConexaoBanco.obterConexao() dentro de try-with-resources.
 */
public class ConexaoBanco {

    private static final String URL     = "jdbc:postgresql://localhost:5433/saudeplus";
    private static final String USUARIO = "postgres";
    private static final String SENHA   = "123456";

    private ConexaoBanco() {}

    /** Retorna uma nova conexao com o banco. Feche-a apos o uso. */
    public static Connection obterConexao() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }

    /**
     * Cria as tabelas do sistema caso ainda nao existam.
     * Chamado uma unica vez na inicializacao da aplicacao.
     */
    public static void inicializarEstrutura() throws SQLException {
        String[] ddls = {
            "CREATE TABLE IF NOT EXISTS paciente ("
            + "  id_paciente SERIAL       PRIMARY KEY,"
            + "  nome        VARCHAR(200) NOT NULL,"
            + "  cpf         VARCHAR(14)  UNIQUE NOT NULL,"
            + "  senha       VARCHAR(255) NOT NULL"
            + ")",

            "CREATE TABLE IF NOT EXISTS tratamento ("
            + "  id_tratamento SERIAL       PRIMARY KEY,"
            + "  tipo_doenca   VARCHAR(200) NOT NULL,"
            + "  data_inicio   DATE         NOT NULL,"
            + "  data_fim      DATE         NOT NULL,"
            + "  id_paciente   INT          NOT NULL"
            + "    REFERENCES paciente(id_paciente) ON DELETE CASCADE"
            + ")",

            "CREATE TABLE IF NOT EXISTS medicacao ("
            + "  id_medicacao  SERIAL       PRIMARY KEY,"
            + "  nome_remedio  VARCHAR(200) NOT NULL,"
            + "  dosagem       VARCHAR(100) NOT NULL,"
            + "  data_hora_uso TIMESTAMP    NOT NULL,"
            + "  id_tratamento INT"
            + "    REFERENCES tratamento(id_tratamento) ON DELETE CASCADE"
            + ")",

            "CREATE TABLE IF NOT EXISTS lembrete ("
            + "  id_lembrete   SERIAL      PRIMARY KEY,"
            + "  tipo_lembrete VARCHAR(20)  NOT NULL,"
            + "  data_hora     TIMESTAMP    NOT NULL,"
            + "  status        VARCHAR(20)  NOT NULL DEFAULT 'PENDENTE',"
            + "  id_medicacao  INT REFERENCES medicacao(id_medicacao) ON DELETE CASCADE,"
            + "  id_tratamento INT REFERENCES tratamento(id_tratamento) ON DELETE CASCADE,"
            + "  especialidade VARCHAR(200),"
            + "  nome_medico   VARCHAR(200),"
            + "  id_paciente   INT REFERENCES paciente(id_paciente) ON DELETE CASCADE"
            + ")"
        };

        try (Connection conn = obterConexao();
             Statement stmt = conn.createStatement()) {
            for (String ddl : ddls) {
                stmt.execute(ddl);
            }
        }
    }
}
