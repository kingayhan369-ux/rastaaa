package ir.purity.app;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    private static final int BG_DARK = 0xFF0A0E0D;
    private static final int CARD_BG = 0xFF11171A;
    private static final int CARD_STROKE = 0xFF1E2A28;
    private static final int GREEN = 0xFF10B981;
    private static final int GREEN_HI = 0xFF34D399;
    private static final int GREEN_DEEP = 0xFF064E3B;
    private static final int TEXT_PRIMARY = 0xFFF1F5F9;
    private static final int TEXT_MUTED = 0xFF94A3B8;
    private static final int TEXT_DISABLED = 0xFF64748B;

    private Prefs prefs;
    private FrameLayout tabContainer;
    private LinearLayout bottomNav;
    private final View[] tabViews = new View[5];
    private final View[] navItems = new View[5];
    private int currentTab = 0;
    private final Handler ticker = new Handler(Looper.getMainLooper());
    private TextView daysBig;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new Prefs(this);

        try {
            getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        } catch (Exception e) {}
        try {
            if (android.os.Build.VERSION.SDK_INT >= 21) {
                getWindow().setStatusBarColor(BG_DARK);
            }
        } catch (Exception e) {}

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG_DARK);

        tabContainer = new FrameLayout(this);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        tabContainer.setLayoutParams(tlp);
        root.addView(tabContainer);

        buildTabs();
        bottomNav = buildBottomNav();
        root.addView(bottomNav);

        setContentView(root);

        int saved = prefs.getSelectedTab();
        if (saved < 0 || saved > 4) saved = 0;
        selectTab(saved, false);
    }

    // ===== Helpers =====

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable box(int color, int radiusDp, int strokeColor, int strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) g.setStroke(dp(strokeDp), strokeColor);
        return g;
    }

    private TextView text(String s, int sizeSp, int color, Typeface tf) {
        TextView tv = new TextView(this);
        tv.setText(s);
        tv.setTextSize(sizeSp);
        tv.setTextColor(color);
        if (tf != null) tv.setTypeface(tf);
        tv.setLineSpacing(dp(2), 1.3f);
        return tv;
    }

    private TextView text(String s, int sizeSp, int color) {
        return text(s, sizeSp, color, Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
    }

    // ===== Tabs =====

    private void buildTabs() {
        for (int i = 0; i < 5; i++) {
            ScrollView sv = new ScrollView(this);
            sv.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            sv.setFillViewport(true);

            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setPadding(dp(16), dp(20), dp(16), dp(20));
            col.setLayoutParams(new ScrollView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            sv.addView(col);

            if (i == 0) buildDaysTab(col);
            else if (i == 1) buildJournalTab(col);
            else if (i == 2) buildReliefTab(col);
            else if (i == 3) buildAchievementsTab(col);
            else buildSettingsTab(col);

            sv.setVisibility(View.GONE);
            tabContainer.addView(sv);
            tabViews[i] = sv;
        }
    }

    private void buildDaysTab(LinearLayout col) {
        TextView title = text("عادت ناخواسته", 20, TEXT_PRIMARY,
                Typeface.create(Typeface.SERIF, Typeface.BOLD));
        title.setGravity(Gravity.RIGHT);
        col.addView(title);

        TextView sub = text("قدم اول شجاعانه", 13, GREEN);
        sub.setGravity(Gravity.RIGHT);
        col.addView(sub);

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER);
        hero.setBackground(box(CARD_BG, 22, CARD_STROKE, 1));
        hero.setPadding(dp(18), dp(28), dp(18), dp(28));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(16);
        hero.setLayoutParams(hlp);

        daysBig = text("۰", 64, GREEN, Typeface.MONOSPACE);
        daysBig.setGravity(Gravity.CENTER);
        hero.addView(daysBig);

        TextView lbl = text("روز", 18, TEXT_MUTED);
        lbl.setGravity(Gravity.CENTER);
        hero.addView(lbl);

        TextView sub2 = text("مدت زمان رهایی و استواری", 15, TEXT_PRIMARY);
        sub2.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams s2lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        s2lp.topMargin = dp(12);
        sub2.setLayoutParams(s2lp);
        hero.addView(sub2);

        col.addView(hero);

        updateDaysCount();
        ticker.removeCallbacksAndMessages(null);
        ticker.postDelayed(new Runnable() {
            @Override public void run() {
                updateDaysCount();
                ticker.postDelayed(this, 1000);
            }
        }, 1000);
    }

    private void updateDaysCount() {
        if (daysBig == null) return;
        long days = (System.currentTimeMillis() - prefs.getStartTs()) / 86400000L;
        if (days < 0) days = 0;
        daysBig.setText(PersianDigits.toFa(days));
    }

    private void buildJournalTab(LinearLayout col) {
        TextView title = text("دفترچه", 22, TEXT_PRIMARY,
                Typeface.create(Typeface.SERIF, Typeface.BOLD));
        title.setGravity(Gravity.RIGHT);
        col.addView(title);

        TextView sub = text("یادداشت‌های شخصی", 13, TEXT_MUTED);
        sub.setGravity(Gravity.RIGHT);
        col.addView(sub);

        TextView empty = text("هنوز یادداشتی ننوشته‌ای", 15, TEXT_DISABLED);
        empty.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(80);
        empty.setLayoutParams(lp);
        col.addView(empty);
    }

    private void buildReliefTab(LinearLayout col) {
        TextView title = text("کمک فوری", 22, TEXT_PRIMARY,
                Typeface.create(Typeface.SERIF, Typeface.BOLD));
        title.setGravity(Gravity.RIGHT);
        col.addView(title);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(box(CARD_BG, 22, CARD_STROKE, 1));
        card.setPadding(dp(18), dp(20), dp(18), dp(20));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(16);
        card.setLayoutParams(lp);

        TextView t = text("آرام‌سازی عمیق (۴-۷-۸-۱۰)", 16, TEXT_PRIMARY);
        card.addView(t);

        TextView s = text("آرامش فوری و مهار وسوسه", 13, GREEN);
        card.addView(s);

        col.addView(card);
    }

    private void buildAchievementsTab(LinearLayout col) {
        TextView title = text("دستاوردها", 22, TEXT_PRIMARY,
                Typeface.create(Typeface.SERIF, Typeface.BOLD));
        title.setGravity(Gravity.RIGHT);
        col.addView(title);

        TextView sub = text("نهاد اراده", 14, GREEN);
        sub.setGravity(Gravity.RIGHT);
        col.addView(sub);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(box(CARD_BG, 22, GREEN_DEEP, 1));
        card.setPadding(dp(18), dp(20), dp(18), dp(20));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(16);
        card.setLayoutParams(lp);

        TextView t = text("جوانه نوپای پاکی", 18, TEXT_PRIMARY);
        card.addView(t);

        TextView s = text("مرحله ۲ از ۲۰", 13, TEXT_MUTED);
        card.addView(s);

        col.addView(card);
    }

    private void buildSettingsTab(LinearLayout col) {
        TextView title = text("تنظیمات", 24, TEXT_PRIMARY,
                Typeface.create(Typeface.SERIF, Typeface.BOLD));
        title.setGravity(Gravity.RIGHT);
        col.addView(title);

        TextView sub = text("حساب و هدف", 14, GREEN);
        sub.setGravity(Gravity.RIGHT);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(16);
        sub.setLayoutParams(slp);
        col.addView(sub);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(box(CARD_BG, 18, CARD_STROKE, 1));
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(10);
        card.setLayoutParams(lp);

        TextView t = text("عادت ناخواسته", 16, TEXT_PRIMARY);
        card.addView(t);

        TextView s = text("هدف ۹۰ روز", 13, TEXT_MUTED);
        card.addView(s);

        col.addView(card);
    }

    // ===== Bottom Nav =====

    private LinearLayout buildBottomNav() {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackground(box(CARD_BG, 28, CARD_STROKE, 1));
        nav.setPadding(dp(8), dp(8), dp(8), dp(12));
        nav.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        String[] labels = {"روز شمار", "دفترچه", "کمک فوری", "دستاوردها", "تنظیمات"};

        for (int i = 0; i < 5; i++) {
            final int idx = i;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setPadding(dp(4), dp(6), dp(4), dp(6));
            item.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            View dot = new View(this);
            LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(4), dp(4));
            dotLp.bottomMargin = dp(4);
            dot.setLayoutParams(dotLp);
            dot.setBackground(box(GREEN, 50, 0, 0));
            dot.setVisibility(View.INVISIBLE);
            item.addView(dot);

            TextView lbl = text(labels[i], 10, TEXT_DISABLED);
            lbl.setGravity(Gravity.CENTER);
            item.addView(lbl);

            item.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { selectTab(idx, true); }
            });

            nav.addView(item);
            navItems[i] = item;
        }
        return nav;
    }

    private void selectTab(int idx, boolean persist) {
        if (idx < 0 || idx > 4) return;
        currentTab = idx;
        for (int i = 0; i < 5; i++) {
            if (tabViews[i] != null) {
                tabViews[i].setVisibility(i == idx ? View.VISIBLE : View.GONE);
            }
            if (navItems[i] != null) {
                LinearLayout item = (LinearLayout) navItems[i];
                View dot = item.getChildAt(0);
                TextView lbl = (TextView) item.getChildAt(1);
                if (dot != null) dot.setVisibility(i == idx ? View.VISIBLE : View.INVISIBLE);
                if (lbl != null) lbl.setTextColor(i == idx ? GREEN : TEXT_DISABLED);
            }
        }
        if (persist) prefs.setSelectedTab(idx);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ticker.removeCallbacksAndMessages(null);
    }
}