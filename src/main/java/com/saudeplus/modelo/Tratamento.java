package main.java.com.saudeplus.modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa um tratamento médico do paciente.
 * Possui relacionamento com Paciente (pertence a um)
 * e com Medicacao (possui vários).
 */
public class Tratamento {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private int idTratamento;
    private String tipoDoenca;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private Paciente paciente;
    private List<Medicacao> medicacoes;
    private List<Lembrete> lembretes;

    // -------------------------------------------------------------------------
    // Construtores
    // -------------------------------------------------------------------------

    public Tratamento() {
        this.medicacoes = new ArrayList<>();
        this.lembretes  = new ArrayList<>();
    }

    public Tratamento(int idTratamento, String tipoDoenca,
                      LocalDate dataInicio, LocalDate dataFim, Paciente paciente) {
        this.idTratamento = idTratamento;
        this.tipoDoenca   = tipoDoenca;
        this.dataInicio   = dataInicio;
        this.dataFim      = dataFim;
        this.paciente     = paciente;
        this.medicacoes   = new ArrayList<>();
        this.lembretes    = new ArrayList<>();
    }

    // -------------------------------------------------------------------------
    // Métodos de negócio
    // -------------------------------------------------------------------------

    /**
     * Adiciona uma medicação ao tratamento.
     */
    public void adicionarMedicacao(Medicacao medicacao) {
        medicacoes.add(medicacao);
        System.out.println("[Medicação] '" + medicacao.getNomeRemedio()
                + "' adicionada ao tratamento de " + tipoDoenca + ".");
    }

    /**
     * Adiciona um lembrete ao tratamento e cria automaticamente um
     * LembreteTratamento para o fim do tratamento, se ainda não existir.
     */
    public void adicionarLembrete(Lembrete lembrete) {
        lembretes.add(lembrete);
    }

    /**
     * Exibe todos os lembretes vinculados ao tratamento.
     * Demonstra polimorfismo ao chamar enviarLembrete() via referência Lembrete.
     */
    public void verificarLembretes() {
        System.out.println("\n--- Tratamento: " + tipoDoenca
                + " | " + dataInicio.format(FMT) + " a " + dataFim.format(FMT) + " ---");
        if (lembretes.isEmpty()) {
            System.out.println("    Nenhum lembrete cadastrado.");
            return;
        }
        for (Lembrete l : lembretes) {
            l.enviarLembrete();
        }
    }

    /**
     * Lista todas as medicações do tratamento.
     */
    public void listarMedicacoes() {
        System.out.println("Medicações do tratamento '" + tipoDoenca + "':");
        if (medicacoes.isEmpty()) {
            System.out.println("  Nenhuma medicação cadastrada.");
            return;
        }
        for (Medicacao m : medicacoes) {
            System.out.println("  " + m);
        }
    }

    // -------------------------------------------------------------------------
    // Getters e Setters
    // -------------------------------------------------------------------------

    public int getIdTratamento() { return idTratamento; }
    public void setIdTratamento(int idTratamento) { this.idTratamento = idTratamento; }

    public String getTipoDoenca() { return tipoDoenca; }
    public void setTipoDoenca(String tipoDoenca) { this.tipoDoenca = tipoDoenca; }

    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }

    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }

    public Paciente getPaciente() { return paciente; }
    public void setPaciente(Paciente paciente) { this.paciente = paciente; }

    public List<Medicacao> getMedicacoes() { return medicacoes; }
    public void setMedicacoes(List<Medicacao> medicacoes) { this.medicacoes = medicacoes; }

    public List<Lembrete> getLembretes() { return lembretes; }
    public void setLembretes(List<Lembrete> lembretes) { this.lembretes = lembretes; }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return "Tratamento{id=" + idTratamento
                + ", doenca='" + tipoDoenca
                + "', inicio=" + dataInicio.format(FMT)
                + ", fim=" + dataFim.format(FMT)
                + ", medicacoes=" + medicacoes.size() + "}";
    }
}
