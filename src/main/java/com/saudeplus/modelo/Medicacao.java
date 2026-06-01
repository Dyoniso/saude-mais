package main.java.com.saudeplus.modelo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Representa um medicamento cadastrado pelo paciente.
 * Encapsula nome, especialidade medica, frequencia de uso e horarios.
 */
public class Medicacao {

    public static final String DIARIA  = "DIARIA";
    public static final String SEMANAL = "SEMANAL";
    public static final String MENSAL  = "MENSAL";
    public static final String UNICO   = "UNICO";

    private static final DateTimeFormatter FMT_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private int idMedicacao;
    private String nomeRemedio;
    private String especialidade;
    private String frequenciaUnidade;
    private int frequenciaIntervalo;
    private LocalDate dataInicio;
    private List<LocalTime> horarios;

    // -------------------------------------------------------------------------
    // Construtores
    // -------------------------------------------------------------------------

    public Medicacao() {
        this.horarios = new ArrayList<>();
    }

    public Medicacao(int idMedicacao, String nomeRemedio,
                     String especialidade, String frequenciaUnidade,
                     int frequenciaIntervalo, LocalDate dataInicio) {
        this.idMedicacao         = idMedicacao;
        this.nomeRemedio         = nomeRemedio;
        this.especialidade       = especialidade;
        this.frequenciaUnidade   = frequenciaUnidade;
        this.frequenciaIntervalo = frequenciaIntervalo;
        this.dataInicio          = dataInicio;
        this.horarios            = new ArrayList<>();
    }

    // -------------------------------------------------------------------------
    // Metodos de negocio
    // -------------------------------------------------------------------------

    /** Retorna descricao legivel da frequencia. Ex: "A cada 2 dias", "Mensalmente". */
    public String getFrequenciaDescricao() {
        if (frequenciaUnidade == null) return "N/A";
        String unidade;
        switch (frequenciaUnidade) {
            case UNICO:   return "Uso unico";
            case DIARIA:  unidade = frequenciaIntervalo == 1 ? "dia"    : "dias";    break;
            case SEMANAL: unidade = frequenciaIntervalo == 1 ? "semana" : "semanas"; break;
            case MENSAL:  unidade = frequenciaIntervalo == 1 ? "mes"    : "meses";   break;
            default:      unidade = frequenciaUnidade.toLowerCase();
        }
        return "A cada " + frequenciaIntervalo + " " + unidade;
    }

    /** Retorna horarios formatados separados por virgula. Ex: "08:00, 20:00". */
    public String getHorariosFormatados() {
        if (horarios == null || horarios.isEmpty()) return "N/A";
        return horarios.stream()
                .map(h -> h.format(FMT_HORA))
                .collect(Collectors.joining(", "));
    }

    // -------------------------------------------------------------------------
    // Getters e Setters
    // -------------------------------------------------------------------------

    public int getIdMedicacao() { return idMedicacao; }
    public void setIdMedicacao(int idMedicacao) { this.idMedicacao = idMedicacao; }

    public String getNomeRemedio() { return nomeRemedio; }
    public void setNomeRemedio(String nomeRemedio) { this.nomeRemedio = nomeRemedio; }

    public String getEspecialidade() { return especialidade; }
    public void setEspecialidade(String especialidade) { this.especialidade = especialidade; }

    public String getFrequenciaUnidade() { return frequenciaUnidade; }
    public void setFrequenciaUnidade(String frequenciaUnidade) { this.frequenciaUnidade = frequenciaUnidade; }

    public int getFrequenciaIntervalo() { return frequenciaIntervalo; }
    public void setFrequenciaIntervalo(int frequenciaIntervalo) { this.frequenciaIntervalo = frequenciaIntervalo; }

    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }

    public List<LocalTime> getHorarios() { return horarios; }
    public void setHorarios(List<LocalTime> horarios) { this.horarios = horarios; }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return "Medicacao{id=" + idMedicacao
                + ", nome='" + nomeRemedio
                + "', especialidade='" + especialidade
                + "', frequencia='" + getFrequenciaDescricao()
                + "', horarios=[" + getHorariosFormatados() + "]}";
    }
}
