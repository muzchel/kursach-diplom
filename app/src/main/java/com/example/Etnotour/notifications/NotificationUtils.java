package com.example.Etnotour.notifications;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import java.util.Calendar;

public class NotificationUtils {

    private static final String CHANNEL_ID = "tour_reminder_channel";
    private static final String CHANNEL_NAME = "Напоминания о турах";

    /**
     * 📅 Планирует напоминание о туре
     */
    public static void scheduleTourReminder(Context context, String tourTitle, Calendar reminderCal) {
        try {
            createNotificationChannel(context);

            Intent intent = new Intent(context, TourReminderReceiver.class);
            intent.putExtra("tour_title", tourTitle);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    (int) System.currentTimeMillis(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        reminderCal.getTimeInMillis(),
                        pendingIntent
                );
            }

            Log.d("NOTIFY_DEBUG", "✅ Напоминание запланировано: " + reminderCal.getTime());

        } catch (Exception e) {
            Log.e("NOTIFY_DEBUG", "Ошибка при планировании уведомления", e);
        }
    }

    /**
     * 📣 Создаёт канал уведомлений (требуется для Android 8+)
     */
    private static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Напоминания о предстоящих турах");

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static String getChannelId() {
        return CHANNEL_ID;
    }
}
