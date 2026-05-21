package main.java.com.saudeplus.modelo;

import java.time.LocalDateTime;

/**
 * Lembrete vinculado ao encerramento de um tratamento médico.
 * Herda de Lembrete e sobrescreve enviarLembrete() com comportamento próprio.
 * Demonstra herança e polimorfismo.
 */
public class LembreteTratamento extends Lembrete {

    private Tratamento tratamento;

    // -------------------------------------------------------------------------
    // Construtores
    // -------------------------------------------------------------------------

    public LembreteTratamento() {
        super();
    }

    public LembreteTratamento(int idLembrete, LocalDateTime dataHora, Tratamento tratamento) {
        super(idLembrete, "TRATAMENTO", dataHora, "PENDENTE");
        this.tratamento = tratamento;
    }

    // -------------------------------------------------------------------------
    // Polimorfismo — implementação do envio de lembrete de tratamento
    // -------------------------------------------------------------------------

    @Override
    public void enviarLembrete() {
        System.out.println("[LEMBRETE - TRATAMENTO] "
                + "Encerramento de '"
                + (tratamento != null ? tratamento.getTipoDoenca() : "N/A")
                + "' em: " + getDataHora().format(FMT)
                + " | Status: " + getStatus());
    }

    @Override
    public String getDescricao() {
        return "Fim do tratamento: "
                + (tratamento != null ? tratamento.getTipoDoenca() : "N/A");
    }

    // -------------------------------------------------------------------------
    // Getters e Setters
    // -------------------------------------------------------------------------

    public Tratamento getTratamento() { return tratamento; }
    public void setTratamento(Tratamento tratamento) { this.tratamento = tratamento; }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return "LembreteTratamento{id=" + getIdLembrete()
                + ", dataHora=" + getDataHora().format(FMT)
                + ", tratamento='" + (tratamento != null ? tratamento.getTipoDoenca() : "N/A") + "'}";
    }
}
