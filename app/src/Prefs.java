package ir.purity.app;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {

    private static final String FILE = "purity_prefs";
    private SharedPreferences sp;

    public Prefs(Context c) {
        this.sp = c.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public long getStartTs() {
        long v = sp.getLong("start_ts", 0L);
        if (v == 0L) {
            v = System.currentTimeMillis();
            sp.edit().putLong("start_ts", v).apply();
        }
        return v;
    }

    public void setStartTs(long ts) { sp.edit().putLong("start_ts", ts).apply(); }

    public int getTargetDays() { return sp.getInt("target_days", 90); }
    public void setTargetDays(int v) { sp.edit().putInt("target_days", v).apply(); }

    public int getDailySaving() { return sp.getInt("daily_saving", 5000); }
    public void setDailySaving(int v) { sp.edit().putInt("daily_saving", v).apply(); }

    public int getThemeMode() { return sp.getInt("theme_mode", 0); }
    public void setThemeMode(int v) { sp.edit().putInt("theme_mode", v).apply(); }

    public int getSelectedTab() { return sp.getInt("selected_tab", 0); }
    public void setSelectedTab(int v) { sp.edit().putInt("selected_tab", v).apply(); }

    public void clearAllExceptTheme() {
        int theme = getThemeMode();
        sp.edit().clear().putInt("theme_mode", theme)
                .putLong("start_ts", System.currentTimeMillis()).apply();
    }
}