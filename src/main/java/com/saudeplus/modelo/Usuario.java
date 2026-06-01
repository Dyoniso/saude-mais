package main.java.com.saudeplus.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe concreta que representa um usuário/paciente do sistema.
 * Herda de Paciente e adiciona a lista de tratamentos.
 * Demonstra herança e reutilização de código.
 */
public class Usuario extends Paciente {

    private List<Tratamento> tratamentos;
    private List<Lembrete> lembretesAvulsos;
    private List<Medicacao> medicacoes;

    // -------------------------------------------------------------------------
    // Construtores
    // -------------------------------------------------------------------------

    public Usuario() {
        this.tratamentos      = new ArrayList<>();
        this.lembretesAvulsos = new ArrayList<>();
        this.medicacoes       = new ArrayList<>();
    }

    public Usuario(int idPaciente, String nome, String cpf, String senha) {
        super(idPaciente, nome, cpf, senha);
        this.tratamentos      = new ArrayList<>();
        this.lembretesAvulsos = new ArrayList<>();
        this.medicacoes       = new ArrayList<>();
    }

    // -------------------------------------------------------------------------
    // Métodos específicos
    // -------------------------------------------------------------------------

    /**
     * Adiciona um novo tratamento à lista do paciente.
     */
    public void adicionarTratamento(Tratamento tratamento) {
        tratamentos.add(tratamento);
        System.out.println("[Tratamento] Tratamento '" + tratamento.getTipoDoenca()
                + "' adicionado para o paciente " + getNome() + ".");
    }

    /**
     * Consulta e exibe todos os lembretes vinculados aos tratamentos do paciente.
     * Demonstra polimorfismo: cada tipo de Lembrete exibe sua mensagem própria.
     */
    public void consultarLembretes() {
        System.out.println("\n===== LEMBRETES DE " + getNome().toUpperCase() + " =====");
        if (tratamentos.isEmpty()) {
            System.out.println("Nenhum tratamento cadastrado.");
            return;
        }
        for (Tratamento t : tratamentos) {
            t.verificarLembretes();
        }
    }

    /**
     * Lista todos os tratamentos do paciente.
     */
    public void listarTratamentos() {
        System.out.println("\n===== TRATAMENTOS DE " + getNome().toUpperCase() + " =====");
        if (tratamentos.isEmpty()) {
            System.out.println("Nenhum tratamento cadastrado.");
            return;
        }
        for (Tratamento t : tratamentos) {
            System.out.println(t);
        }
    }

    // -------------------------------------------------------------------------
    // Implementação do método abstrato (polimorfismo)
    // -------------------------------------------------------------------------

    @Override
    public void exibirInformacoes() {
        System.out.println("=== DADOS DO PACIENTE ===");
        System.out.println("ID      : " + getIdPaciente());
        System.out.println("Nome    : " + getNome());
        System.out.println("CPF     : " + getCpf());
        System.out.println("Tratamentos cadastrados: " + tratamentos.size());
    }

    // -------------------------------------------------------------------------
    // Getters e Setters
    // -------------------------------------------------------------------------

    public List<Tratamento> getTratamentos() {
        return tratamentos;
    }

    public void setTratamentos(List<Tratamento> tratamentos) {
        this.tratamentos = tratamentos;
    }

    public List<Lembrete> getLembretesAvulsos() {
        return lembretesAvulsos;
    }

    public void adicionarLembreteAvulso(Lembrete lembrete) {
        lembretesAvulsos.add(lembrete);
    }

    public List<Medicacao> getMedicacoes() {
        return medicacoes;
    }

    public void setMedicacoes(List<Medicacao> medicacoes) {
        this.medicacoes = medicacoes;
    }

    public void adicionarMedicacao(Medicacao medicacao) {
        medicacoes.add(medicacao);
    }
}
