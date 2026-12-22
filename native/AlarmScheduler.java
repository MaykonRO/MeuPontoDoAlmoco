package br.com.maykon.voltadoalmoco;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

/**
 * Agenda e cancela os alarmes (fim do almoço e aviso de X minutos antes).
 * Usa setAlarmClock: horário exato, funciona com a tela apagada e no modo de economia (Doze).
 * Guarda os horários em SharedPreferences para reagendar depois de reiniciar o celular.
 */
public class AlarmScheduler {

    static final String PREFS = "volta_alarmes";
    static final String KIND_END = "end";
    static final String KIND_PRE = "pre";
    static final String ACTION_ALARM = "br.com.maykon.voltadoalmoco.ALARM";

    private static int requestCode(String kind) {
        return KIND_END.equals(kind) ? 7301 : 7302;
    }

    private static PendingIntent firePending(Context ctx, String kind, String text) {
        Intent i = new Intent(ctx, AlarmReceiver.class);
        i.setAction(ACTION_ALARM);
        i.putExtra("kind", kind);
        i.putExtra("text", text == null ? "" : text);
        return PendingIntent.getBroadcast(
                ctx, requestCode(kind), i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Retorna false se o Android não permitir alarme exato; o app usa a notificação comum no lugar. */
    static boolean schedule(Context ctx, String kind, long atMillis, String text) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return false;
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) return false;

        Intent open = new Intent(ctx, MainActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPi = PendingIntent.getActivity(
                ctx, requestCode(kind) + 100, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        am.setAlarmClock(new AlarmManager.AlarmClockInfo(atMillis, openPi), firePending(ctx, kind, text));
        prefs(ctx).edit()
                .putLong("at_" + kind, atMillis)
                .putString("text_" + kind, text == null ? "" : text)
                .apply();
        return true;
    }

    static void cancel(Context ctx, String kind) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(firePending(ctx, kind, ""));
        forget(ctx, kind);
    }

    static void forget(Context ctx, String kind) {
        prefs(ctx).edit().remove("at_" + kind).remove("text_" + kind).apply();
    }

    /** Depois de reiniciar o celular: agenda de novo o que ainda está no futuro. */
    static void rescheduleAll(Context ctx) {
        SharedPreferences p = prefs(ctx);
        long now = System.currentTimeMillis();
        for (String kind : new String[]{KIND_END, KIND_PRE}) {
            long at = p.getLong("at_" + kind, 0L);
            if (at <= 0L) continue;
            if (at > now) {
                schedule(ctx, kind, at, p.getString("text_" + kind, ""));
            } else {
                forget(ctx, kind);
            }
        }
    }

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
