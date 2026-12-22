package br.com.maykon.voltadoalmoco;

import android.content.Intent;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/** Ponte entre o app (JavaScript) e o alarme nativo. */
@CapacitorPlugin(name = "Alarm")
public class AlarmPlugin extends Plugin {

    @PluginMethod
    public void schedule(PluginCall call) {
        try {
            String kind = call.getString("kind");
            Long at = call.getLong("at");
            if (kind == null || at == null) {
                call.reject("kind e at são obrigatórios");
                return;
            }
            boolean ok = AlarmScheduler.schedule(getContext(), kind, at, call.getString("text", ""));
            if (!ok) {
                call.reject("O Android não permitiu alarme com horário exato");
                return;
            }
            call.resolve(new JSObject());
        } catch (Throwable t) {
            call.reject("Agendar alarme falhou: " + t);
        }
    }

    @PluginMethod
    public void cancel(PluginCall call) {
        try {
            String kind = call.getString("kind");
            if (kind != null) AlarmScheduler.cancel(getContext(), kind);
            call.resolve(new JSObject());
        } catch (Throwable t) {
            call.reject("Cancelar alarme falhou: " + t);
        }
    }

    /** Para o alarme que está tocando agora (por exemplo, ao limpar o registro no app). */
    @PluginMethod
    public void stop(PluginCall call) {
        try {
            getContext().startService(
                    new Intent(getContext(), AlarmService.class).setAction(AlarmService.ACTION_STOP));
            call.resolve(new JSObject());
        } catch (Throwable t) {
            call.reject("Parar alarme falhou: " + t);
        }
    }
}
