package com.senacdf.belezamobile.ui.Historico;

public class Agendamento {
    private int idAgendamento;
    private String servicoNome;
    private String tipoPratica;
    private String data;
    private String horario;
    private String status;

    public Agendamento(int idAgendamento, String servicoNome, String tipoPratica, String data, String horario, String status) {
        this.idAgendamento = idAgendamento;
        this.servicoNome = servicoNome;
        this.tipoPratica = tipoPratica;
        this.data = data;
        // Formata de 08:00:00 para 08:00
        this.horario = (horario != null && horario.length() >= 5) ? horario.substring(0, 5) : horario;
        this.status = status;
    }

    public int getIdAgendamento() { return idAgendamento; }
    public String getServicoNome() { return servicoNome; }
    public String getTipoPratica() { return tipoPratica; }
    public String getData() { return data; }
    public String getHorario() { return horario; }
    public String getStatus() { return status; }
}