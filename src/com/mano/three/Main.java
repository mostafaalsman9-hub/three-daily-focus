package com.mano.three;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#120A1F"), CARD = Color.parseColor("#251538"), PINK = Color.parseColor("#F472B6"), TXT = Color.parseColor("#F5EEFF"), SUB = Color.parseColor("#A996C4"), GRN = Color.parseColor("#4ADE80");
    SharedPreferences sp; JSONObject db; LinearLayout body; SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US); int offset = 0;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String day(int off) { Calendar c = Calendar.getInstance(); c.add(Calendar.DAY_OF_YEAR, off); return f.format(c.getTime()); }
    JSONArray tasks(String d) { JSONArray a = db.optJSONArray(d); if (a == null) { a = new JSONArray(); try { db.put(d, a); } catch (Exception e) {} } return a; }
    void save() { sp.edit().putString("db", db.toString()).apply(); render(); }
    boolean complete(String d) { JSONArray a = db.optJSONArray(d); if (a == null || a.length() < 3) return false; for (int i = 0; i < a.length(); i++) if (!a.optJSONObject(i).optBoolean("d")) return false; return true; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { db = new JSONObject(sp.getString("db", "{}")); } catch (Exception e) { db = new JSONObject(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); body.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(body); setContentView(sv); render();
    }

    void render() {
        body.removeAllViews(); final String d = day(offset); JSONArray a = tasks(d);
        body.addView(tv("3️⃣ ثلاثة", 30, PINK, true)); body.addView(tv("٣ مهام بس كل يوم. الباقي مش مهم.", 14, SUB, false));
        int streak = 0; for (int i = offset == 0 && !complete(day(0)) ? 1 : 0; i < 400; i++) { if (complete(day(-i))) streak++; else break; }
        LinearLayout top = new LinearLayout(this); top.setPadding(dp(14), dp(12), dp(14), dp(12)); top.setBackground(bg(CARD, 18)); top.setGravity(Gravity.CENTER_VERTICAL);
        TextView prev = tv("▶", 22, PINK, true), next = tv("◀", 22, PINK, true); prev.setPadding(dp(14), dp(6), dp(14), dp(6)); next.setPadding(dp(14), dp(6), dp(14), dp(6));
        prev.setOnClickListener(v -> { offset--; render(); }); next.setOnClickListener(v -> { if (offset < 1) { offset++; render(); } });
        TextView dt = tv((offset == 0 ? "اليوم" : offset == 1 ? "بكرة" : offset == -1 ? "امبارح" : "") + "\n" + d, 15, TXT, true); dt.setGravity(Gravity.CENTER);
        top.addView(prev); top.addView(dt, new LinearLayout.LayoutParams(0, -2, 1)); top.addView(next); body.addView(top, lp(14));
        body.addView(tv("🔥 سلسلة الأيام الكاملة: " + streak, 16, streak > 0 ? PINK : SUB, true), lp(12));
        int done = 0; for (int i = 0; i < a.length(); i++) if (a.optJSONObject(i).optBoolean("d")) done++;
        for (int i = 0; i < 3; i++) {
            final int k = i; TextView t;
            if (i < a.length()) {
                JSONObject o = a.optJSONObject(i); boolean dn = o.optBoolean("d"); t = tv((dn ? "✅  " : "⭕  ") + o.optString("t"), 18, dn ? GRN : TXT, true);
                t.setOnClickListener(v -> { try { a.optJSONObject(k).put("d", !a.optJSONObject(k).optBoolean("d")); } catch (Exception e) {} save(); });
                t.setOnLongClickListener(v -> { new AlertDialog.Builder(this).setMessage("حذف هذه المهمة؟").setPositiveButton("حذف", (x, w) -> { a.remove(k); save(); }).setNegativeButton("إلغاء", null).show(); return true; });
            } else {
                t = tv("＋  أضف مهمة " + (i + 1), 16, SUB, false); t.setOnClickListener(v -> add(d, a));
            }
            t.setPadding(dp(18), dp(20), dp(18), dp(20)); t.setBackground(bg(i < a.length() ? CARD : Color.parseColor("#1A0F2B"), 18)); body.addView(t, lp(10));
        }
        if (a.length() == 3 && done == 3) body.addView(tv("🎉 خلصت الـ٣! يوم ناجح.", 16, GRN, true), lp(12));
        if (done < a.length() && offset == 0) {
            TextView c = tv("↪️ رحّل غير المنجز لبكرة", 15, Color.BLACK, true); c.setGravity(Gravity.CENTER); c.setPadding(dp(16), dp(12), dp(16), dp(12)); c.setBackground(bg(PINK, 16));
            c.setOnClickListener(v -> carry()); body.addView(c, lp(14));
        }
        body.addView(tv("آخر ٧ أيام", 14, SUB, true), lp(20));
        LinearLayout wk = new LinearLayout(this); wk.setWeightSum(7);
        for (int i = 6; i >= 0; i--) { JSONArray w = db.optJSONArray(day(-i)); int dn = 0; if (w != null) for (int j = 0; j < w.length(); j++) if (w.optJSONObject(j).optBoolean("d")) dn++;
            TextView x = tv(dn == 3 ? "🟩" : dn > 0 ? "🟨" : "⬛", 24, TXT, false); x.setGravity(Gravity.CENTER); wk.addView(x, new LinearLayout.LayoutParams(0, -2, 1)); }
        body.addView(wk, lp(6));
    }

    void add(final String d, final JSONArray a) {
        final EditText e = new EditText(this); e.setHint("المهمة المهمة"); e.setSingleLine(true); e.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        FrameLayout w = new FrameLayout(this); w.setPadding(dp(20), dp(10), dp(20), 0); w.addView(e);
        new AlertDialog.Builder(this).setTitle("مهمة جديدة").setView(w).setPositiveButton("إضافة", (x, y) -> {
            if (e.getText().toString().trim().isEmpty()) return;
            try { JSONObject o = new JSONObject(); o.put("t", e.getText().toString().trim()); o.put("d", false); a.put(o); } catch (Exception ex) {} save(); }).setNegativeButton("إلغاء", null).show();
    }

    void carry() {
        JSONArray a = tasks(day(0)), n = tasks(day(1)); int moved = 0;
        for (int i = 0; i < a.length() && n.length() < 3; i++) { JSONObject o = a.optJSONObject(i); if (!o.optBoolean("d")) { try { JSONObject c = new JSONObject(); c.put("t", o.optString("t")); c.put("d", false); n.put(c); moved++; } catch (Exception e) {} } }
        Toast.makeText(this, moved > 0 ? "اترحّل " + moved + " لبكرة" : "بكرة ممتلئ (٣ مهام)", Toast.LENGTH_SHORT).show(); save();
    }
}
