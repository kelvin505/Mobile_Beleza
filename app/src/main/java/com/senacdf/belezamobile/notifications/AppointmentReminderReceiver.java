package com.senacdf.belezamobile.notifications;

import android.Manifest;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.senacdf.belezamobile.MainActivity;
import com.senacdf.belezamobile.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AppointmentReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        int appointmentId = intent.getIntExtra(AppointmentReminderScheduler.EXTRA_APPOINTMENT_ID, -1);
        long appointmentTime = intent.getLongExtra(AppointmentReminderScheduler.EXTRA_APPOINTMENT_TIME, 0L);
        if (appointmentId < 0 || appointmentTime <= System.currentTimeMillis()) return;

        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) return;

        String service = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_SERVICE);
        String unit = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_UNIT);
        String date = new SimpleDateFormat("dd/MM/yyyy 'às' HH:mm", new Locale("pt", "BR"))
                .format(new Date(appointmentTime));
        long remaining = appointmentTime - System.currentTimeMillis();
        String title = remaining <= 24L * 60 * 60 * 1000
                ? "Seu agendamento está próximo"
                : "Lembrete do seu agendamento";
        String content = (service == null || service.trim().isEmpty() ? "Seu procedimento" : service)
                + " está marcado para " + date + (unit == null || unit.trim().isEmpty() ? "" : " em " + unit) + ".";

        Intent openApp = new Intent(context, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra("id_agendamento", appointmentId);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent contentIntent = PendingIntent.getActivity(context, appointmentId, openApp, flags);

        NotificationCompat.Builder notification = new NotificationCompat.Builder(context, AppointmentReminderScheduler.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notifications)
                .setContentTitle(title)
                .setContentText(content)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(content))
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setWhen(appointmentTime)
                .setShowWhen(true);

        try {
            NotificationManagerCompat.from(context).notify(appointmentId, notification.build());
            AppointmentReminderScheduler.markNotified(context, appointmentId);
        } catch (SecurityException ignored) {
            // O usuário pode ter desativado a permissão depois que o alarme foi criado.
        }
    }
}
