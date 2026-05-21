package main.java.com.saudeplus.modelo;

/**
 * Classe abstrata que representa um paciente no sistema.
 * Aplica encapsulamento e serve de base para herança.
 */
public abstract class Paciente {

    private int idPaciente;
    private String nome;
    private String cpf;
    private String senha;

    // -------------------------------------------------------------------------
    // Construtores
    // -------------------------------------------------------------------------

    public Paciente() {}

    public Paciente(int idPaciente, String nome, String cpf, String senha) {
        this.idPaciente = idPaciente;
        this.nome       = nome;
        this.cpf        = cpf;
        this.senha      = senha;
    }

    // -------------------------------------------------------------------------
    // Método abstrato — cada subclasse define como exibe suas informações
    // -------------------------------------------------------------------------

    public abstract void exibirInformacoes();

    // -------------------------------------------------------------------------
    // Getters e Setters
    // -------------------------------------------------------------------------

    public int getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(int idPaciente) {
        this.idPaciente = idPaciente;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return "Paciente{id=" + idPaciente + ", nome='" + nome + "', cpf='" + cpf + "'}";
    }
}
