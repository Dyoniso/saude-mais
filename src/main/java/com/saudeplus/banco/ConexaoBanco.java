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
     * Cria as tabelas do sistema caso ainda nao existam e aplica migracoes necessarias.
     * Chamado uma unica vez na inicializacao da aplicacao.
     */
    public static void inicializarEstrutura() throws SQLException {
        String[] ddls = {
            // paciente — sem alteracoes
            "CREATE TABLE IF NOT EXISTS paciente ("
            + "  id_paciente SERIAL       PRIMARY KEY,"
            + "  nome        VARCHAR(200) NOT NULL,"
            + "  cpf         VARCHAR(14)  UNIQUE NOT NULL,"
            + "  senha       VARCHAR(255) NOT NULL"
            + ")",

            // tratamento — mantido por compatibilidade retroativa
            "CREATE TABLE IF NOT EXISTS tratamento ("
            + "  id_tratamento SERIAL       PRIMARY KEY,"
            + "  tipo_doenca   VARCHAR(200) NOT NULL,"
            + "  data_inicio   DATE         NOT NULL,"
            + "  data_fim      DATE         NOT NULL,"
            + "  id_paciente   INT          NOT NULL"
            + "    REFERENCES paciente(id_paciente) ON DELETE CASCADE"
            + ")",

            // medicacao — nova estrutura (instalacoes novas)
            "CREATE TABLE IF NOT EXISTS medicacao ("
            + "  id_medicacao         SERIAL       PRIMARY KEY,"
            + "  nome_remedio         VARCHAR(200) NOT NULL,"
            + "  dosagem              VARCHAR(100) NOT NULL,"
            + "  especialidade        VARCHAR(200),"
            + "  frequencia_unidade   VARCHAR(10)  NOT NULL DEFAULT 'DIARIA',"
            + "  frequencia_intervalo INT          NOT NULL DEFAULT 1,"
            + "  data_inicio          DATE         NOT NULL DEFAULT CURRENT_DATE,"
            + "  id_paciente          INT REFERENCES paciente(id_paciente) ON DELETE CASCADE,"
            + "  id_tratamento        INT REFERENCES tratamento(id_tratamento) ON DELETE CASCADE"
            + ")",

            // horario_medicacao — multiplos horarios por medicacao
            "CREATE TABLE IF NOT EXISTS horario_medicacao ("
            + "  id_horario   SERIAL PRIMARY KEY,"
            + "  id_medicacao INT    NOT NULL"
            + "    REFERENCES medicacao(id_medicacao) ON DELETE CASCADE,"
            + "  horario      TIME   NOT NULL"
            + ")",

            // lembrete — single-table inheritance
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
             java.sql.Statement stmt = conn.createStatement()) {
            for (String ddl : ddls) {
                stmt.execute(ddl);
            }
        }

        // Migracoes seguras para instalacoes existentes com schema antigo.
        // Cada instrucao e executada independentemente; erros sao ignorados
        // (coluna ja existe ou nao existe conforme instalacao).
        String[] migracoes = {
            "ALTER TABLE medicacao ALTER COLUMN data_hora_uso DROP NOT NULL",
            "ALTER TABLE medicacao ALTER COLUMN dosagem DROP NOT NULL",
            "ALTER TABLE medicacao ADD COLUMN IF NOT EXISTS especialidade        VARCHAR(200)",
            "ALTER TABLE medicacao ADD COLUMN IF NOT EXISTS frequencia_unidade   VARCHAR(10) DEFAULT 'DIARIA'",
            "ALTER TABLE medicacao ADD COLUMN IF NOT EXISTS frequencia_intervalo INT         DEFAULT 1",
            "ALTER TABLE medicacao ADD COLUMN IF NOT EXISTS data_inicio          DATE        DEFAULT CURRENT_DATE",
            "ALTER TABLE medicacao ADD COLUMN IF NOT EXISTS id_paciente          INT REFERENCES paciente(id_paciente) ON DELETE CASCADE"
        };

        try (Connection conn = obterConexao();
             java.sql.Statement stmt = conn.createStatement()) {
            for (String m : migracoes) {
                try {
                    stmt.execute(m);
                } catch (SQLException ignore) {
                    // ignorado: coluna inexistente em instalacao nova ou ja migrada
                }
            }
        }
    }
}
