package br.com.maykon.voltadoalmoco;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/** Chamado pelo Android no horário do alarme. Liga o serviço que toca e vibra. */
public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        String kind = intent.getStringExtra("kind");
        String text = intent.getStringExtra("text");
        if (kind != null) AlarmScheduler.forget(ctx, kind);

        Intent svc = new Intent(ctx, AlarmService.class)
                .setAction(AlarmService.ACTION_START)
                .putExtra("kind", kind)
                .putExtra("text", text == null ? "" : text);
        if (Build.VERSION.SDK_INT >= 26) {
            ctx.startForegroundService(svc);
        } else {
            ctx.startService(svc);
        }
    }
}
