package main.java.com.saudeplus.dao;

import main.java.com.saudeplus.banco.ConexaoBanco;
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
 * DAO de Medicacao — operacoes CRUD na tabela medicacao via JDBC nativo.
 */
public class MedicacaoDAO {

    /**
     * Insere uma medicacao e atualiza o idMedicacao gerado pelo banco.
     * idTratamento pode ser null para medicacoes avulsas.
     */
    public void inserir(Medicacao medicacao, Integer idTratamento) throws SQLException {
        String sql = "INSERT INTO medicacao (nome_remedio, dosagem, data_hora_uso, id_tratamento) "
                   + "VALUES (?, ?, ?, ?) RETURNING id_medicacao";
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, medicacao.getNomeRemedio());
            stmt.setString(2, medicacao.getDosagem());
            stmt.setTimestamp(3, Timestamp.valueOf(medicacao.getDataHoraUso()));
            if (idTratamento != null) {
                stmt.setInt(4, idTratamento);
            } else {
                stmt.setNull(4, Types.INTEGER);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    medicacao.setIdMedicacao(rs.getInt(1));
                }
            }
        }
    }

    /**
     * Retorna todas as medicacoes de um tratamento.
     */
    public List<Medicacao> listarPorTratamento(int idTratamento) throws SQLException {
        String sql = "SELECT id_medicacao, nome_remedio, dosagem, data_hora_uso "
                   + "FROM medicacao WHERE id_tratamento = ? ORDER BY id_medicacao";
        List<Medicacao> lista = new ArrayList<>();
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idTratamento);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Medicacao(
                        rs.getInt("id_medicacao"),
                        rs.getString("nome_remedio"),
                        rs.getString("dosagem"),
                        rs.getTimestamp("data_hora_uso").toLocalDateTime()
                    ));
                }
            }
        }
        return lista;
    }

    /**
     * Atualiza nome_remedio, dosagem e data_hora_uso.
     */
    public void atualizar(Medicacao medicacao) throws SQLException {
        String sql = "UPDATE medicacao SET nome_remedio = ?, dosagem = ?, data_hora_uso = ? "
                   + "WHERE id_medicacao = ?";
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, medicacao.getNomeRemedio());
            stmt.setString(2, medicacao.getDosagem());
            stmt.setTimestamp(3, Timestamp.valueOf(medicacao.getDataHoraUso()));
            stmt.setInt(4, medicacao.getIdMedicacao());
            stmt.executeUpdate();
        }
    }

    /**
     * Remove uma medicacao pelo id.
     */
    public void deletar(int idMedicacao) throws SQLException {
        String sql = "DELETE FROM medicacao WHERE id_medicacao = ?";
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idMedicacao);
            stmt.executeUpdate();
        }
    }
}
