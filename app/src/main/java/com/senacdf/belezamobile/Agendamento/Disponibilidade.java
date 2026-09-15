package com.senacdf.belezamobile.Agendamento;

import androidx.annotation.NonNull;

public class Disponibilidade {
    private int id;
    private String horaInicio;
    private String horaFim;
    private int vagas;

    public Disponibilidade(int id, String horaInicio, String horaFim, int vagas) {
        this.id = id;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
        this.vagas = vagas;
    }

    public int getId() { return id; }
    public String getHoraInicio() { return horaInicio; }
    public String getHoraFim() { return horaFim; }
    public int getVagas() { return vagas; }

    @NonNull
    @Override
    public String toString() {
        String hI = (horaInicio.length() > 5 ? horaInicio.substring(0, 5) : horaInicio);
        String hF = (horaFim != null && horaFim.length() > 5 ? " às " + horaFim.substring(0, 5) : "");
        return hI + hF + " (" + vagas + " vagas)";
    }
}