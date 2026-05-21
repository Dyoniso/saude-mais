package main.java.com.saudeplus.dao;

import main.java.com.saudeplus.banco.ConexaoBanco;
import main.java.com.saudeplus.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO de Usuario — operacoes CRUD na tabela paciente via JDBC nativo.
 */
public class UsuarioDAO {

    /**
     * Insere um novo usuario e atualiza o idPaciente gerado pelo banco.
     */
    public void inserir(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO paciente (nome, cpf, senha) VALUES (?, ?, ?) RETURNING id_paciente";
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getCpf());
            stmt.setString(3, usuario.getSenha());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    usuario.setIdPaciente(rs.getInt(1));
                }
            }
        }
    }

    /**
     * Busca um usuario pelo CPF. Retorna null se nao encontrado.
     */
    public Usuario buscarPorCpf(String cpf) throws SQLException {
        String sql = "SELECT id_paciente, nome, cpf, senha FROM paciente WHERE cpf = ?";
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cpf);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                        rs.getInt("id_paciente"),
                        rs.getString("nome"),
                        rs.getString("cpf"),
                        rs.getString("senha")
                    );
                }
            }
        }
        return null;
    }

    /**
     * Atualiza nome e senha do usuario.
     */
    public void atualizar(Usuario usuario) throws SQLException {
        String sql = "UPDATE paciente SET nome = ?, senha = ? WHERE id_paciente = ?";
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getSenha());
            stmt.setInt(3, usuario.getIdPaciente());
            stmt.executeUpdate();
        }
    }

    /**
     * Remove o usuario e todos os seus dados (CASCADE no banco).
     */
    public void deletar(int idPaciente) throws SQLException {
        String sql = "DELETE FROM paciente WHERE id_paciente = ?";
        try (Connection conn = ConexaoBanco.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPaciente);
            stmt.executeUpdate();
        }
    }
}
