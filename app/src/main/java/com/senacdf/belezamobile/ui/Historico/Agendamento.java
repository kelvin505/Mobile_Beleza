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
        this.data = formatarData(data);
        // Formata de 08:00:00 para 08:00
        this.horario = (horario != null && horario.length() >= 5) ? horario.substring(0, 5) : horario;
        this.status = status;
    }

    private String formatarData(String dataIso) {
        if (dataIso == null || dataIso.length() < 10) return dataIso;
        try {
            String[] partes = dataIso.split("-");
            if (partes.length == 3) {
                return partes[2] + "/" + partes[1] + "/" + partes[0];
            }
        } catch (Exception ignored) {}
        return dataIso;
    }

    public int getIdAgendamento() { return idAgendamento; }
    public String getServicoNome() { return servicoNome; }
    public String getTipoPratica() { return tipoPratica; }
    public String getData() { return data; }
    public String getHorario() { return horario; }
    public String getStatus() { return status; }
}