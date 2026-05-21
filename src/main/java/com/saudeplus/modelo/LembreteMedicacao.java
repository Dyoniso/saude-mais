package main.java.com.saudeplus.modelo;

import java.time.LocalDateTime;

/**
 * Lembrete específico para o horário de tomar um medicamento.
 * Herda de Lembrete e sobrescreve enviarLembrete() com comportamento próprio.
 * Demonstra herança e polimorfismo.
 */
public class LembreteMedicacao extends Lembrete {

    private Medicacao medicacao;

    // -------------------------------------------------------------------------
    // Construtores
    // -------------------------------------------------------------------------

    public LembreteMedicacao() {
        super();
    }

    public LembreteMedicacao(int idLembrete, LocalDateTime dataHora, Medicacao medicacao) {
        super(idLembrete, "MEDICACAO", dataHora, "PENDENTE");
        this.medicacao = medicacao;
    }

    // -------------------------------------------------------------------------
    // Polimorfismo — implementação do envio de lembrete de medicação
    // -------------------------------------------------------------------------

    @Override
    public void enviarLembrete() {
        System.out.println("[LEMBRETE - MEDICACAO] "
                + "Tomar '"
                + (medicacao != null ? medicacao.getNomeRemedio() : "N/A")
                + "' | Dosagem: "
                + (medicacao != null ? medicacao.getDosagem() : "N/A")
                + " | Horario: " + getDataHora().format(FMT)
                + " | Status: " + getStatus());
    }

    @Override
    public String getDescricao() {
        if (medicacao == null) return "Medicamento N/A";
        return medicacao.getNomeRemedio() + " " + medicacao.getDosagem();
    }

    // -------------------------------------------------------------------------
    // Getters e Setters
    // -------------------------------------------------------------------------

    public Medicacao getMedicacao() { return medicacao; }
    public void setMedicacao(Medicacao medicacao) { this.medicacao = medicacao; }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return "LembreteMedicacao{id=" + getIdLembrete()
                + ", remedio='" + (medicacao != null ? medicacao.getNomeRemedio() : "N/A")
                + "', horario=" + getDataHora().format(FMT) + "}";
    }
}
