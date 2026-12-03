package com.senacdf.belezamobile.notifications;

public class AppointmentReminder {
    public final int appointmentId;
    public final String serviceName;
    public final String unitName;
    public final long appointmentTimeMillis;

    public AppointmentReminder(int appointmentId, String serviceName, String unitName, long appointmentTimeMillis) {
        this.appointmentId = appointmentId;
        this.serviceName = serviceName;
        this.unitName = unitName;
        this.appointmentTimeMillis = appointmentTimeMillis;
    }
}
