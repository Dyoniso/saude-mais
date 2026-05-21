package main.java.com.saudeplus.modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Representa uma medicação associada a um tratamento.
 * Encapsula nome, dosagem e data/hora de uso do medicamento.
 */
public class Medicacao {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int idMedicacao;
    private String nomeRemedio;
    private String dosagem;
    private LocalDateTime dataHoraUso;

    // -------------------------------------------------------------------------
    // Construtores
    // -------------------------------------------------------------------------

    public Medicacao() {}

    public Medicacao(int idMedicacao, String nomeRemedio, String dosagem, LocalDateTime dataHoraUso) {
        this.idMedicacao  = idMedicacao;
        this.nomeRemedio  = nomeRemedio;
        this.dosagem      = dosagem;
        this.dataHoraUso  = dataHoraUso;
    }

    // -------------------------------------------------------------------------
    // Métodos de negócio
    // -------------------------------------------------------------------------

    /**
     * Simula a administração do medicamento, exibindo uma mensagem de confirmação.
     */
    public void adicionarMedicacao() {
        System.out.println("[Administracao] Medicamento '" + nomeRemedio
                + "' | Dosagem: " + dosagem
                + " | Data/Hora: " + (dataHoraUso != null ? dataHoraUso.format(FMT) : "N/A")
                + " -- remedio administrado com sucesso.");
    }

    // -------------------------------------------------------------------------
    // Getters e Setters
    // -------------------------------------------------------------------------

    public int getIdMedicacao() { return idMedicacao; }
    public void setIdMedicacao(int idMedicacao) { this.idMedicacao = idMedicacao; }

    public String getNomeRemedio() { return nomeRemedio; }
    public void setNomeRemedio(String nomeRemedio) { this.nomeRemedio = nomeRemedio; }

    public String getDosagem() { return dosagem; }
    public void setDosagem(String dosagem) { this.dosagem = dosagem; }

    public LocalDateTime getDataHoraUso() { return dataHoraUso; }
    public void setDataHoraUso(LocalDateTime dataHoraUso) { this.dataHoraUso = dataHoraUso; }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return "Medicacao{id=" + idMedicacao
                + ", nome='" + nomeRemedio
                + "', dosagem='" + dosagem
                + "', dataHora=" + (dataHoraUso != null ? dataHoraUso.format(FMT) : "N/A") + "}";
    }
}
