package main.java.com.saudeplus.modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Classe abstrata que representa um lembrete do sistema.
 * Define a estrutura comum e o contrato (enviarLembrete) para todas as subclasses.
 * Base para polimorfismo: cada tipo de lembrete envia notificações de forma distinta.
 */
public abstract class Lembrete {

    protected static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int idLembrete;
    private String tipoLembrete;
    private LocalDateTime dataHora;
    private String status;

    // -------------------------------------------------------------------------
    // Construtores
    // -------------------------------------------------------------------------

    public Lembrete() {}

    public Lembrete(int idLembrete, String tipoLembrete, LocalDateTime dataHora, String status) {
        this.idLembrete    = idLembrete;
        this.tipoLembrete  = tipoLembrete;
        this.dataHora      = dataHora;
        this.status        = status;
    }

    // -------------------------------------------------------------------------
    // Métodos abstratos e concretos
    // -------------------------------------------------------------------------

    public abstract void enviarLembrete();

    /** Retorna descrição resumida para exibição no checklist. */
    public abstract String getDescricao();

    /** Marca o lembrete como concluído. */
    public void concluir() {
        this.status = "CONCLUIDO";
    }

    // -------------------------------------------------------------------------
    // Getters e Setters
    // -------------------------------------------------------------------------

    public int getIdLembrete() { return idLembrete; }
    public void setIdLembrete(int idLembrete) { this.idLembrete = idLembrete; }

    public String getTipoLembrete() { return tipoLembrete; }
    public void setTipoLembrete(String tipoLembrete) { this.tipoLembrete = tipoLembrete; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return "Lembrete{id=" + idLembrete
                + ", tipo='" + tipoLembrete
                + "', dataHora=" + (dataHora != null ? dataHora.format(FMT) : "N/A")
                + ", status='" + status + "'}";
    }
}
