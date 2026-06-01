package main.java.com.saudeplus.dao;

import main.java.com.saudeplus.banco.ConexaoBanco;
import main.java.com.saudeplus.modelo.Medicacao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO de Medicacao — operacoes CRUD nas tabelas medicacao e horario_medicacao via JDBC nativo.
 */
public class MedicacaoDAO {

    /**
     * Insere uma medicacao para o paciente e seus horarios associados.
     */
    public void inserir(Medicacao medicacao, int idPaciente) throws SQLException {
        String sql =
            "INSERT INTO medicacao "
            + "(nome_remedio, especialidade, frequencia_unidade, "
            + " frequencia_intervalo, data_inicio, id_paciente) "
            + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id_medicacao";
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, medicacao.getNomeRemedio());
            stmt.setString(2, medicacao.getEspecialidade());
            stmt.setString(3, medicacao.getFrequenciaUnidade());
            stmt.setInt(4, medicacao.getFrequenciaIntervalo());
            stmt.setDate(5, Date.valueOf(medicacao.getDataInicio()));
            stmt.setInt(6, idPaciente);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    medicacao.setIdMedicacao(rs.getInt(1));
                }
            }
        }
        inserirHorarios(medicacao);
    }

    /**
     * Insere os horarios da medicacao na tabela horario_medicacao.
     */
    private void inserirHorarios(Medicacao medicacao) throws SQLException {
        if (medicacao.getHorarios().isEmpty()) return;
        String sql = "INSERT INTO horario_medicacao (id_medicacao, horario) VALUES (?, ?)";
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (java.time.LocalTime horario : medicacao.getHorarios()) {
                stmt.setInt(1, medicacao.getIdMedicacao());
                stmt.setTime(2, Time.valueOf(horario));
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    /**
     * Retorna todas as medicacoes do paciente, com seus horarios carregados.
     */
    public List<Medicacao> listarPorPaciente(int idPaciente) throws SQLException {
        String sql =
            "SELECT m.id_medicacao, m.nome_remedio, m.especialidade, "
            + "m.frequencia_unidade, m.frequencia_intervalo, m.data_inicio, "
            + "h.horario "
            + "FROM medicacao m "
            + "LEFT JOIN horario_medicacao h ON m.id_medicacao = h.id_medicacao "
            + "WHERE m.id_paciente = ? "
            + "ORDER BY m.id_medicacao, h.horario";

        Map<Integer, Medicacao> map = new LinkedHashMap<>();
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPaciente);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id_medicacao");
                    Medicacao med = map.get(id);
                    if (med == null) {
                        Date di = rs.getDate("data_inicio");
                        med = new Medicacao(
                            id,
                            rs.getString("nome_remedio"),
                            rs.getString("especialidade"),
                            rs.getString("frequencia_unidade"),
                            rs.getInt("frequencia_intervalo"),
                            di != null ? di.toLocalDate() : LocalDate.now()
                        );
                        map.put(id, med);
                    }
                    Time t = rs.getTime("horario");
                    if (t != null) {
                        med.getHorarios().add(t.toLocalTime());
                    }
                }
            }
        }
        return new ArrayList<>(map.values());
    }

    /**
     * Retorna as medicacoes de um tratamento (compatibilidade retroativa).
     */
    public List<Medicacao> listarPorTratamento(int idTratamento) throws SQLException {
        return new ArrayList<>();
    }

    /**
     * Atualiza os dados principais da medicacao.
     */
    public void atualizar(Medicacao medicacao) throws SQLException {
        String sql =
            "UPDATE medicacao SET nome_remedio = ?, especialidade = ?, "
            + "frequencia_unidade = ?, frequencia_intervalo = ? "
            + "WHERE id_medicacao = ?";
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, medicacao.getNomeRemedio());
            stmt.setString(2, medicacao.getEspecialidade());
            stmt.setString(3, medicacao.getFrequenciaUnidade());
            stmt.setInt(4, medicacao.getFrequenciaIntervalo());
            stmt.setInt(5, medicacao.getIdMedicacao());
            stmt.executeUpdate();
        }
    }

    /**
     * Remove uma medicacao e seus horarios (CASCADE no banco).
     */
    public void deletar(int idMedicacao) throws SQLException {
        String sql = "DELETE FROM medicacao WHERE id_medicacao = ?";
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idMedicacao);
            stmt.executeUpdate();
        }
    }

    /**
     * Remove todas as medicacoes (e horarios via CASCADE) de um paciente.
     */
    public void deletarPorPaciente(int idPaciente) throws SQLException {
        String sql = "DELETE FROM medicacao WHERE id_paciente = ?";
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPaciente);
            stmt.executeUpdate();
        }
    }
}

