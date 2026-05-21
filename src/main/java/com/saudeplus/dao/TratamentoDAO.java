package main.java.com.saudeplus.dao;

import main.java.com.saudeplus.banco.ConexaoBanco;
import main.java.com.saudeplus.modelo.Tratamento;
import main.java.com.saudeplus.modelo.Usuario;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de Tratamento — operacoes CRUD na tabela tratamento via JDBC nativo.
 */
public class TratamentoDAO {

    /**
     * Insere um tratamento e atualiza o idTratamento gerado pelo banco.
     */
    public void inserir(Tratamento tratamento) throws SQLException {
        String sql = "INSERT INTO tratamento (tipo_doenca, data_inicio, data_fim, id_paciente) "
                   + "VALUES (?, ?, ?, ?) RETURNING id_tratamento";
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tratamento.getTipoDoenca());
            stmt.setDate(2, Date.valueOf(tratamento.getDataInicio()));
            stmt.setDate(3, Date.valueOf(tratamento.getDataFim()));
            stmt.setInt(4, tratamento.getPaciente().getIdPaciente());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    tratamento.setIdTratamento(rs.getInt(1));
                }
            }
        }
    }

    /**
     * Retorna todos os tratamentos do usuario, sem medicacoes e lembretes pre-carregados.
     */
    public List<Tratamento> listarPorPaciente(Usuario usuario) throws SQLException {
        String sql = "SELECT id_tratamento, tipo_doenca, data_inicio, data_fim "
                   + "FROM tratamento WHERE id_paciente = ? ORDER BY id_tratamento";
        List<Tratamento> lista = new ArrayList<>();
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, usuario.getIdPaciente());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Tratamento(
                        rs.getInt("id_tratamento"),
                        rs.getString("tipo_doenca"),
                        rs.getDate("data_inicio").toLocalDate(),
                        rs.getDate("data_fim").toLocalDate(),
                        usuario
                    ));
                }
            }
        }
        return lista;
    }

    /**
     * Atualiza tipo_doenca, data_inicio e data_fim do tratamento.
     */
    public void atualizar(Tratamento tratamento) throws SQLException {
        String sql = "UPDATE tratamento SET tipo_doenca = ?, data_inicio = ?, data_fim = ? "
                   + "WHERE id_tratamento = ?";
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tratamento.getTipoDoenca());
            stmt.setDate(2, Date.valueOf(tratamento.getDataInicio()));
            stmt.setDate(3, Date.valueOf(tratamento.getDataFim()));
            stmt.setInt(4, tratamento.getIdTratamento());
            stmt.executeUpdate();
        }
    }

    /**
     * Remove o tratamento e todos os seus dados relacionados (CASCADE no banco).
     */
    public void deletar(int idTratamento) throws SQLException {
        String sql = "DELETE FROM tratamento WHERE id_tratamento = ?";
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idTratamento);
            stmt.executeUpdate();
        }
    }
}
