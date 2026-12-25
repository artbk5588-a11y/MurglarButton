package com.artem.murglarbutton;

import android.content.ComponentName;
import android.graphics.PixelFormat;
import android.media.session.*;
import android.os.*;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.view.*;
import android.widget.*;
import java.util.Locale;

public class ButtonService extends NotificationListenerService {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private WindowManager wm;
    private Button button;
    private WindowManager.LayoutParams lp;
    private String screen = "";

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            screen = ScreenTrackerService.getCurrentClass();
            // Diagnostic phase: show on any DriveDeck screen. Do not gate
            // visibility on a Murglar session or an assumed Activity name.
            if (driveDeckPackageOnScreen()) show(); else hide();
            handler.postDelayed(this, 2000);
        }
    };

    private boolean driveDeckPackageOnScreen() {
        return "ru.drivedeck.launcher".equals(ScreenTrackerService.getCurrentPackage());
    }

    @Override public void onListenerConnected() {
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        handler.removeCallbacks(tick);
        handler.post(tick);
    }
    @Override public void onListenerDisconnected() { handler.removeCallbacks(tick); hide(); }
    @Override public void onDestroy() { handler.removeCallbacks(tick); hide(); super.onDestroy(); }

    private android.media.session.MediaController find() {
        try {
            MediaSessionManager m = (MediaSessionManager) getSystemService(MEDIA_SESSION_SERVICE);
            for (android.media.session.MediaController c : m.getActiveSessions(new ComponentName(this, ButtonService.class)))
                if (c.getPackageName().toLowerCase(Locale.US).contains("murglar")) return c;
        } catch (SecurityException ignored) {}
        return null;
    }

    private void show() {
        if (button != null || !Settings.canDrawOverlays(this)) return;
        button = new Button(this);
        button.setText("⬇ Скачать");
        lp = new WindowManager.LayoutParams(-2, -2,
                Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                        : WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        button.setOnTouchListener(new View.OnTouchListener() {
            float x, y; int startX, startY; long down; boolean moved;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    x = e.getRawX(); y = e.getRawY(); startX = lp.x; startY = lp.y;
                    down = e.getEventTime(); moved = false;
                } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    float dx = e.getRawX() - x, dy = e.getRawY() - y;
                    if (Math.abs(dx) > 20 || Math.abs(dy) > 20) moved = true;
                    if (moved) { lp.x = startX + (int) dx; lp.y = startY + (int) dy; wm.updateViewLayout(v, lp); }
                } else if (e.getAction() == MotionEvent.ACTION_UP && !moved) {
                    press(e.getEventTime() - down > 700);
                }
                return true;
            }
        });
        wm.addView(button, lp);
    }

    private void hide() {
        if (button != null) { wm.removeView(button); button = null; }
    }

    // Short press: run Murglar's download action. Long press: show screen and available actions.
    private void press(boolean list) {
        if (list) say("Экран: " + (screen.isEmpty() ? "не определён" : screen));
        android.media.session.MediaController c = find();
        PlaybackState s = c == null ? null : c.getPlaybackState();
        if (s == null) { say("Murglar не играет"); return; }
        StringBuilder names = new StringBuilder("Кнопки Murglar:");
        for (PlaybackState.CustomAction a : s.getCustomActions()) {
            String id = (a.getAction() + " " + a.getName()).toLowerCase(Locale.ROOT);
            names.append('\n').append(a.getName()).append(" (").append(a.getAction()).append(')');
            if (!list && (id.contains("download") || id.contains("скач"))) {
                c.getTransportControls().sendCustomAction(a, a.getExtras());
                say("Команда скачивания отправлена");
                return;
            }
        }
        say(list ? names.toString() : "Murglar не отдаёт кнопку скачивания. Подержите для списка.");
    }

    private void say(String text) { Toast.makeText(this, text, Toast.LENGTH_LONG).show(); }
}
