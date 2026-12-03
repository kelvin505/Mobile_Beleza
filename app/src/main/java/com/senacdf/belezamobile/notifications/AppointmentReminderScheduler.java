package com.senacdf.belezamobile.notifications;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class AppointmentReminderScheduler {
    static final String CHANNEL_ID = "appointment_reminders";
    static final String ACTION_REMIND = "com.senacdf.belezamobile.ACTION_APPOINTMENT_REMINDER";
    static final String EXTRA_APPOINTMENT_ID = "appointment_id";
    static final String EXTRA_SERVICE = "service_name";
    static final String EXTRA_UNIT = "unit_name";
    static final String EXTRA_APPOINTMENT_TIME = "appointment_time";
    private static final String PREFS = "appointment_reminder_prefs";
    private static final String KEY_IDS = "scheduled_ids";
    private static final String KEY_NOTIFIED = "notified_ids";
    private static final long ONE_DAY_MS = 24L * 60 * 60 * 1000;

    private AppointmentReminderScheduler() {}

    public static void sync(Context context, List<AppointmentReminder> appointments) {
        Context appContext = context.getApplicationContext();
        ensureChannel(appContext);

        SharedPreferences prefs = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        Set<String> oldIds = new HashSet<>(prefs.getStringSet(KEY_IDS, Collections.emptySet()));
        Set<String> notified = new HashSet<>(prefs.getStringSet(KEY_NOTIFIED, Collections.emptySet()));
        Set<String> newIds = new HashSet<>();
        SharedPreferences.Editor editor = prefs.edit();
        long now = System.currentTimeMillis();

        for (AppointmentReminder appointment : appointments) {
            if (appointment.appointmentTimeMillis <= now) continue;

            String id = Integer.toString(appointment.appointmentId);
            String timeKey = "appointment_time_" + id;
            String triggerKey = "trigger_time_" + id;
            String serviceKey = "service_" + id;
            String unitKey = "unit_" + id;
            long previousAppointmentTime = prefs.getLong(timeKey, -1L);
            long triggerTime;

            if (previousAppointmentTime != appointment.appointmentTimeMillis) {
                notified.remove(id);
                triggerTime = Math.max(now + 2_000L, appointment.appointmentTimeMillis - ONE_DAY_MS);
                editor.putLong(timeKey, appointment.appointmentTimeMillis);
                editor.putLong(triggerKey, triggerTime);
            } else {
                triggerTime = prefs.getLong(triggerKey, Math.max(now + 2_000L, appointment.appointmentTimeMillis - ONE_DAY_MS));
            }

            editor.putString(serviceKey, appointment.serviceName);
            editor.putString(unitKey, appointment.unitName);
            newIds.add(id);
            oldIds.remove(id);

            if (!notified.contains(id)) {
                schedule(appContext, appointment.appointmentId, appointment.serviceName, appointment.unitName,
                        appointment.appointmentTimeMillis, Math.max(now + 1_000L, triggerTime));
            }
        }

        for (String removedId : oldIds) {
            try {
                int appointmentId = Integer.parseInt(removedId);
                cancel(appContext, appointmentId);
                NotificationManager notificationManager =
                        (NotificationManager) appContext.getSystemService(Context.NOTIFICATION_SERVICE);
                if (notificationManager != null) notificationManager.cancel(appointmentId);
            } catch (NumberFormatException ignored) {
            }
            editor.remove("appointment_time_" + removedId)
                    .remove("trigger_time_" + removedId)
                    .remove("service_" + removedId)
                    .remove("unit_" + removedId);
            notified.remove(removedId);
        }

        editor.putStringSet(KEY_IDS, newIds)
                .putStringSet(KEY_NOTIFIED, notified)
                .apply();
    }

    static void rescheduleAfterBoot(Context context) {
        Context appContext = context.getApplicationContext();
        SharedPreferences prefs = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        Set<String> ids = new HashSet<>(prefs.getStringSet(KEY_IDS, Collections.emptySet()));
        Set<String> notified = new HashSet<>(prefs.getStringSet(KEY_NOTIFIED, Collections.emptySet()));
        long now = System.currentTimeMillis();

        for (String id : ids) {
            if (notified.contains(id)) continue;
            long appointmentTime = prefs.getLong("appointment_time_" + id, -1L);
            if (appointmentTime <= now) continue;

            try {
                long trigger = prefs.getLong("trigger_time_" + id, now + 1_000L);
                schedule(appContext, Integer.parseInt(id), prefs.getString("service_" + id, "seu procedimento"),
                        prefs.getString("unit_" + id, ""), appointmentTime, Math.max(now + 1_000L, trigger));
            } catch (NumberFormatException ignored) {
            }
        }
    }

    static void markNotified(Context context, int appointmentId) {
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        Set<String> notified = new HashSet<>(prefs.getStringSet(KEY_NOTIFIED, Collections.emptySet()));
        notified.add(Integer.toString(appointmentId));
        prefs.edit().putStringSet(KEY_NOTIFIED, notified).apply();
    }

    private static void schedule(Context context, int appointmentId, String serviceName, String unitName,
                                 long appointmentTime, long triggerTime) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        PendingIntent pendingIntent = pendingIntent(context, appointmentId, serviceName, unitName, appointmentTime);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
        } else {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
        }
    }

    private static void cancel(Context context, int appointmentId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) alarmManager.cancel(pendingIntent(context, appointmentId, null, null, 0L));
    }

    private static PendingIntent pendingIntent(Context context, int appointmentId, String serviceName,
                                               String unitName, long appointmentTime) {
        Intent intent = new Intent(context, AppointmentReminderReceiver.class)
                .setAction(ACTION_REMIND)
                .setData(Uri.parse("beleza://appointment/" + appointmentId))
                .putExtra(EXTRA_APPOINTMENT_ID, appointmentId)
                .putExtra(EXTRA_SERVICE, serviceName)
                .putExtra(EXTRA_UNIT, unitName)
                .putExtra(EXTRA_APPOINTMENT_TIME, appointmentTime);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(context, appointmentId, intent, flags);
    }

    private static void ensureChannel(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null || manager.getNotificationChannel(CHANNEL_ID) != null) return;
        NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Lembretes de agendamento",
                NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription("Avisos sobre procedimentos agendados para as próximas 24 horas");
        manager.createNotificationChannel(channel);
    }
}
