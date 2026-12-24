package com.artem.murglarbutton;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        add(root, "1. Разрешить поверх окон", new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())));
        add(root, "2. Дать доступ к уведомлениям",
                new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
        add(root, "3. Разрешить отслеживание экрана DriveDeck",
                new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        TextView note = new TextView(this);
        note.setText("В специальных возможностях включите «Murglar Button — экран DriveDeck». Кнопка будет показываться только на экране MusicActivity DriveDeck при активной сессии Murglar.");
        note.setPadding(16, 16, 16, 16);
        root.addView(note);
        setContentView(root);
    }
    private void add(LinearLayout root, String text, Intent intent) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(v -> {
            try { startActivity(intent); }
            catch (Exception e) { Toast.makeText(this, "Нет такого экрана настроек", Toast.LENGTH_LONG).show(); }
        });
        root.addView(b);
    }
}
