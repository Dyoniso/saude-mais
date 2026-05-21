package main.java.com.saudeplus.modelo;

import java.time.LocalDateTime;

/**
 * Lembrete específico para consultas médicas agendadas.
 * Herda de Lembrete e sobrescreve enviarLembrete() com comportamento próprio.
 * Demonstra herança e polimorfismo.
 */
public class LembreteConsulta extends Lembrete {

    private String especialidade;
    private String nomeMedico;

    // -------------------------------------------------------------------------
    // Construtores
    // -------------------------------------------------------------------------

    public LembreteConsulta() {
        super();
    }

    public LembreteConsulta(int idLembrete, LocalDateTime dataHora,
                             String especialidade, String nomeMedico) {
        super(idLembrete, "CONSULTA", dataHora, "PENDENTE");
        this.especialidade = especialidade;
        this.nomeMedico    = nomeMedico;
    }

    // -------------------------------------------------------------------------
    // Polimorfismo — implementação do envio de lembrete de consulta
    // -------------------------------------------------------------------------

    @Override
    public void enviarLembrete() {
        System.out.println("[LEMBRETE - CONSULTA] "
                + "Data/Hora: " + getDataHora().format(FMT)
                + " | Especialidade: " + especialidade
                + " | Medico(a): " + nomeMedico
                + " | Status: " + getStatus());
    }

    @Override
    public String getDescricao() {
        return "Consulta: " + especialidade + " - " + nomeMedico;
    }

    // -------------------------------------------------------------------------
    // Getters e Setters
    // -------------------------------------------------------------------------

    public String getEspecialidade() { return especialidade; }
    public void setEspecialidade(String especialidade) { this.especialidade = especialidade; }

    public String getNomeMedico() { return nomeMedico; }
    public void setNomeMedico(String nomeMedico) { this.nomeMedico = nomeMedico; }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return "LembreteConsulta{id=" + getIdLembrete()
                + ", dataHora=" + getDataHora().format(FMT)
                + ", especialidade='" + especialidade
                + "', medico='" + nomeMedico + "'}";
    }
}
