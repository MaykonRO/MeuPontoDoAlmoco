package br.com.maykon.voltadoalmoco;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Depois de reiniciar o celular ou atualizar o app, agenda de novo os alarmes que faltam. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        AlarmScheduler.rescheduleAll(ctx);
    }
}
