package main.java.com.saudeplus.dao;

import main.java.com.saudeplus.banco.ConexaoBanco;
import main.java.com.saudeplus.modelo.Lembrete;
import main.java.com.saudeplus.modelo.LembreteConsulta;
import main.java.com.saudeplus.modelo.LembreteMedicacao;
import main.java.com.saudeplus.modelo.LembreteTratamento;
import main.java.com.saudeplus.modelo.Medicacao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de Lembrete — single-table inheritance mapeada via coluna tipo_lembrete.
 * Suporta LembreteMedicacao, LembreteTratamento e LembreteConsulta.
 */
public class LembreteDAO {

    /**
     * Insere qualquer subclasse de Lembrete.
     * idTratamento: FK para o tratamento dono do lembrete (null para avulsos).
     * idPaciente:   FK para o paciente (null quando vinculado a tratamento).
     */
    public void inserir(Lembrete lembrete, Integer idTratamento, Integer idPaciente)
            throws SQLException {
        String sql =
            "INSERT INTO lembrete "
            + "(tipo_lembrete, data_hora, status, id_medicacao, id_tratamento, "
            + " especialidade, nome_medico, id_paciente) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id_lembrete";

        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, lembrete.getTipoLembrete());
            stmt.setTimestamp(2, Timestamp.valueOf(lembrete.getDataHora()));
            stmt.setString(3, lembrete.getStatus());

            // id_medicacao — apenas LembreteMedicacao
            if (lembrete instanceof LembreteMedicacao) {
                LembreteMedicacao lm = (LembreteMedicacao) lembrete;
                if (lm.getMedicacao() != null) {
                    stmt.setInt(4, lm.getMedicacao().getIdMedicacao());
                } else {
                    stmt.setNull(4, Types.INTEGER);
                }
            } else {
                stmt.setNull(4, Types.INTEGER);
            }

            // id_tratamento
            if (idTratamento != null) {
                stmt.setInt(5, idTratamento);
            } else {
                stmt.setNull(5, Types.INTEGER);
            }

            // especialidade e nome_medico — apenas LembreteConsulta
            if (lembrete instanceof LembreteConsulta) {
                LembreteConsulta lc = (LembreteConsulta) lembrete;
                stmt.setString(6, lc.getEspecialidade());
                stmt.setString(7, lc.getNomeMedico());
            } else {
                stmt.setNull(6, Types.VARCHAR);
                stmt.setNull(7, Types.VARCHAR);
            }

            // id_paciente — avulsos
            if (idPaciente != null) {
                stmt.setInt(8, idPaciente);
            } else {
                stmt.setNull(8, Types.INTEGER);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    lembrete.setIdLembrete(rs.getInt(1));
                }
            }
        }
    }

    /**
     * Retorna todos os lembretes vinculados a um tratamento.
     */
    public List<Lembrete> listarPorTratamento(int idTratamento) throws SQLException {
        String sql =
            "SELECT l.id_lembrete, l.tipo_lembrete, l.data_hora, l.status, "
            + "l.especialidade, l.nome_medico, l.id_medicacao, "
            + "m.nome_remedio, m.dosagem, m.data_hora_uso "
            + "FROM lembrete l "
            + "LEFT JOIN medicacao m ON l.id_medicacao = m.id_medicacao "
            + "WHERE l.id_tratamento = ? ORDER BY l.data_hora";
        return executarConsulta(sql, idTratamento);
    }

    /**
     * Retorna os lembretes avulsos (sem tratamento) de um paciente.
     */
    public List<Lembrete> listarAvulsosPorPaciente(int idPaciente) throws SQLException {
        String sql =
            "SELECT l.id_lembrete, l.tipo_lembrete, l.data_hora, l.status, "
            + "l.especialidade, l.nome_medico, l.id_medicacao, "
            + "m.nome_remedio, m.dosagem, m.data_hora_uso "
            + "FROM lembrete l "
            + "LEFT JOIN medicacao m ON l.id_medicacao = m.id_medicacao "
            + "WHERE l.id_paciente = ? AND l.id_tratamento IS NULL ORDER BY l.data_hora";
        return executarConsulta(sql, idPaciente);
    }

    private List<Lembrete> executarConsulta(String sql, int parametro) throws SQLException {
        List<Lembrete> lista = new ArrayList<>();
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, parametro);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearLembrete(rs));
                }
            }
        }
        return lista;
    }

    private Lembrete mapearLembrete(ResultSet rs) throws SQLException {
        int    id      = rs.getInt("id_lembrete");
        String tipo    = rs.getString("tipo_lembrete");
        java.time.LocalDateTime dataHora = rs.getTimestamp("data_hora").toLocalDateTime();
        String status  = rs.getString("status");

        if ("MEDICACAO".equals(tipo)) {
            Medicacao med = null;
            int idMed = rs.getInt("id_medicacao");
            if (!rs.wasNull()) {
                Timestamp ts = rs.getTimestamp("data_hora_uso");
                med = new Medicacao(
                    idMed,
                    rs.getString("nome_remedio"),
                    rs.getString("dosagem"),
                    ts != null ? ts.toLocalDateTime() : null
                );
            }
            LembreteMedicacao lm = new LembreteMedicacao(id, dataHora, med);
            lm.setStatus(status);
            return lm;
        }

        if ("TRATAMENTO".equals(tipo)) {
            LembreteTratamento lt = new LembreteTratamento(id, dataHora, null);
            lt.setStatus(status);
            return lt;
        }

        if ("CONSULTA".equals(tipo)) {
            LembreteConsulta lc = new LembreteConsulta(
                id, dataHora,
                rs.getString("especialidade"),
                rs.getString("nome_medico")
            );
            lc.setStatus(status);
            return lc;
        }

        // fallback para tipos desconhecidos
        LembreteConsulta fallback = new LembreteConsulta(id, dataHora, "", "");
        fallback.setTipoLembrete(tipo);
        fallback.setStatus(status);
        return fallback;
    }

    /**
     * Atualiza apenas o status de um lembrete.
     */
    public void atualizarStatus(int idLembrete, String status) throws SQLException {
        String sql = "UPDATE lembrete SET status = ? WHERE id_lembrete = ?";
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, idLembrete);
            stmt.executeUpdate();
        }
    }

    /**
     * Remove um lembrete pelo id.
     */
    public void deletar(int idLembrete) throws SQLException {
        String sql = "DELETE FROM lembrete WHERE id_lembrete = ?";
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idLembrete);
            stmt.executeUpdate();
        }
    }
}
