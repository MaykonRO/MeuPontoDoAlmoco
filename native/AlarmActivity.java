package br.com.maykon.voltadoalmoco;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;

/** Tela do alarme: aparece por cima da tela de bloqueio, com um botão grande para parar. */
public class AlarmActivity extends Activity {

    private static WeakReference<AlarmActivity> current;

    static void closeIfOpen() {
        AlarmActivity a = current == null ? null : current.get();
        if (a != null) {
            a.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    a.finish();
                }
            });
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        current = new WeakReference<>(this);

        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                            | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        String text = getIntent().getStringExtra("text");
        float d = getResources().getDisplayMetrics().density;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.parseColor("#070a10"));
        root.setPadding((int) (24 * d), (int) (24 * d), (int) (24 * d), (int) (24 * d));

        if (text != null && !text.isEmpty()) {
            TextView msg = new TextView(this);
            msg.setText(text);
            msg.setTextColor(Color.parseColor("#e8f0ff"));
            msg.setTextSize(26);
            msg.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            mp.bottomMargin = (int) (32 * d);
            root.addView(msg, mp);
        }

        Button stop = new Button(this);
        stop.setText("Parar");
        stop.setAllCaps(false);
        stop.setTextSize(34);
        stop.setTextColor(Color.WHITE);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#2b78f0"));
        bg.setCornerRadius(24 * d);
        stop.setBackground(bg);
        stop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopAlarm();
            }
        });
        root.addView(stop, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) (180 * d)));

        setContentView(root);
    }

    @Override
    public void onBackPressed() {
        stopAlarm();
    }

    private void stopAlarm() {
        startService(new Intent(this, AlarmService.class).setAction(AlarmService.ACTION_STOP));
        finish();
    }

    @Override
    protected void onDestroy() {
        if (current != null && current.get() == this) current = null;
        super.onDestroy();
    }
}
