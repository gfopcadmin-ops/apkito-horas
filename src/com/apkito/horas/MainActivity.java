package com.apkito.horas;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apkito.uikit.Ui;

import java.util.Calendar;

/**
 * Horas e Datas — soma/subtração de horas, duração de jornada (com intervalo) e dias entre datas.
 * APKito, com.apkito.horas.
 */
public class MainActivity extends Activity {
    private static final int C1 = 0xFF6D28D9, C2 = 0xFFC084FC;
    private static final int DARK = 0xFF1E1035, AMBER = 0xFFFDE68A;

    private Ui ui;
    private EditText h1, h2, ent, sai, inter, d1, d2;
    private TextView[] opChips = new TextView[2];
    private int op = 0;
    private LinearLayout outSoma, outJornada, outDias;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ui = new Ui(this);
        ui.statusBar(C1);
        LinearLayout root = ui.col();
        root.addView(ui.hero("APKito · El tiempo bien dicho", "Horarios y fechas",
                "Suma horas, calcula tu viaje por intervalos y descubre cuántos días quedan entre dos fechas.", C1, C2));
        LinearLayout body = ui.body();
        root.addView(body);

        // ---- 1. somar horas ----
        LinearLayout c1 = ui.card();
        c1.addView(ui.tv("Sumar o restar horas", 17, ui.ink, true));
        LinearLayout r = ui.row();
        LinearLayout a = ui.col(), bb = ui.col();
        a.addView(ui.tv("Hora 1 (hh:mm)", 13, ui.muted, false));
        h1 = (EditText) ui.input("Ej: 08:30", false);
        a.addView(h1, ui.match(6));
        bb.addView(ui.tv("Hora 2 (hh:mm)", 13, ui.muted, false));
        h2 = (EditText) ui.input("Ej: 02:45", false);
        bb.addView(h2, ui.match(6));
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        l1.rightMargin = ui.dp(10);
        r.addView(a, l1);
        r.addView(bb, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        c1.addView(r, ui.match(6));
        LinearLayout or = ui.row();
        String[] ops = {"Añadir (+)", "Restar (-)"};
        for (int i = 0; i < 2; i++) {
            final int idx = i;
            TextView ch = ui.chip(ops[i], i == 0, C1);
            ch.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { op = idx; paintOp(); } });
            opChips[i] = ch;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = ui.dp(8); lp.topMargin = ui.dp(8);
            or.addView(ch, lp);
        }
        c1.addView(or);
        TextView b1 = ui.button("Calcular", C1, C2);
        b1.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { soma(); } });
        c1.addView(b1);
        outSoma = ui.col();
        c1.addView(outSoma);
        body.addView(c1);

        // ---- 2. jornada ----
        LinearLayout c2 = ui.card();
        c2.addView(ui.tv("Jornada laboral", 17, ui.ink, true));
        LinearLayout jr = ui.row();
        LinearLayout je = ui.col(), js = ui.col(), ji = ui.col();
        je.addView(ui.tv("Prohibido", 13, ui.muted, false));
        ent = (EditText) ui.input("08:00", false);
        je.addView(ent, ui.match(6));
        js.addView(ui.tv("Salida", 13, ui.muted, false));
        sai = (EditText) ui.input("17:00", false);
        js.addView(sai, ui.match(6));
        ji.addView(ui.tv("Intervalo (min)", 13, ui.muted, false));
        inter = (EditText) ui.input("60", true);
        inter.setText("60");
        ji.addView(inter, ui.match(6));
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f); lp1.rightMargin = ui.dp(8);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f); lp2.rightMargin = ui.dp(8);
        jr.addView(je, lp1); jr.addView(js, lp2); jr.addView(ji, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        c2.addView(jr, ui.match(6));
        TextView b2 = ui.button("calcular viaje", C1, C2);
        b2.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { jornada(); } });
        c2.addView(b2);
        outJornada = ui.col();
        c2.addView(outJornada);
        body.addView(c2);

        // ---- 3. dias entre datas ----
        LinearLayout c3 = ui.card();
        c3.addView(ui.tv("Días entre fechas", 17, ui.ink, true));
        LinearLayout dr = ui.row();
        LinearLayout da = ui.col(), db = ui.col();
        da.addView(ui.tv("Fecha de inicio", 13, ui.muted, false));
        d1 = (EditText) ui.input("dd/mm/aaaa", false);
        da.addView(d1, ui.match(6));
        db.addView(ui.tv("Fecha de finalización", 13, ui.muted, false));
        d2 = (EditText) ui.input("dd/mm/aaaa", false);
        db.addView(d2, ui.match(6));
        dr.addView(da, l1);
        dr.addView(db, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        c3.addView(dr, ui.match(6));
        TextView b3 = ui.button("contar dias", C1, C2);
        b3.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { dias(); } });
        c3.addView(b3);
        outDias = ui.col();
        c3.addView(outDias);
        body.addView(c3);

        LinearLayout rules = ui.card();
        rules.addView(ui.tv("como usar", 16, ui.ink, true));
        rules.addView(rule("Formatos de hora", "Utilice hh:mm (por ejemplo, 08:30, 45:10) u horas decimales (por ejemplo, 8,5). El resultado aparece en horas:minutos y en horas decimales, útil para nóminas y bancos de tiempo."));
        rules.addView(rule("Viaje que cambia el día", "Si la salida es menor que la entrada (por ejemplo, de 22:00 a 06:00), la aplicación agrega 24 horas: el turno de noche se calcula correctamente."));
        rules.addView(rule("Días hábiles", "El cómputo de días hábiles considera de lunes a viernes y no descuenta feriados. Para conocer los plazos oficiales, consulte el calendario de días festivos."));
        body.addView(rules);

        TextView foot = ui.tv("Hecho por APKito · sin conexión, sin anuncios y sin permisos.", 12, ui.muted, false);
        foot.setPadding(0, ui.dp(14), 0, 0);
        body.addView(foot);

        setContentView(ui.scroll(root));
        paintOp();
        Calendar now = Calendar.getInstance();
        d1.setText(String.format("%02d/%02d/%04d", now.get(Calendar.DAY_OF_MONTH), now.get(Calendar.MONTH) + 1, now.get(Calendar.YEAR)));
        now.add(Calendar.DAY_OF_MONTH, 30);
        d2.setText(String.format("%02d/%02d/%04d", now.get(Calendar.DAY_OF_MONTH), now.get(Calendar.MONTH) + 1, now.get(Calendar.YEAR)));
    }

    private LinearLayout rule(String t, String d) {
        LinearLayout c = ui.col();
        c.setPadding(0, ui.dp(8), 0, 0);
        c.addView(ui.tv(t, 14.5f, ui.ink, true));
        c.addView(ui.tv(d, 13, ui.muted, false));
        return c;
    }

    private void paintOp() {
        for (int i = 0; i < 2; i++) {
            boolean on = i == op;
            opChips[i].setTextColor(on ? 0xFFFFFFFF : ui.ink);
            opChips[i].setBackground(on ? ui.rd(C1, 20) : ui.rdStroke(ui.card, 20, ui.line, 1.2f));
            opChips[i].setTypeface(on ? Ui.heavy() : Typeface.DEFAULT);
        }
    }

    /** "8:30" or "8,5" or "8.5" -> minutes; NaN if invalid. */
    static double parseMinutes(String s) {
        if (s == null) return Double.NaN;
        s = s.trim().replace("h", ":").replace("H", ":");
        if (s.length() == 0) return Double.NaN;
        if (s.indexOf(':') >= 0) {
            String[] p = s.split(":");
            if (p.length < 2) return Double.NaN;
            try {
                double hh = Double.parseDouble(p[0].trim());
                double mm = Double.parseDouble(p[1].trim());
                double ss = p.length > 2 ? Double.parseDouble(p[2].trim()) : 0;
                if (mm < 0 || mm >= 60 || hh < 0 || ss < 0 || ss >= 60) return Double.NaN;
                int sign = 1;
                if (p[0].trim().startsWith("-")) sign = -1;
                return sign * (Math.abs(hh) * 60 + mm + ss / 60.0);
            } catch (Exception e) { return Double.NaN; }
        }
        double v = Ui.parse(s);
        return v == v ? v * 60 : Double.NaN;
    }

    static String hm(double minutes) {
        boolean neg = minutes < 0;
        long tot = Math.round(Math.abs(minutes));
        long h = tot / 60, m = tot % 60;
        return (neg ? "-" : "") + String.format("%02d:%02d", h, m);
    }

    private void resultPanel(LinearLayout out, String title, String big, String sub, String[]... extras) {
        out.removeAllViews();
        LinearLayout p = ui.panel(DARK, 22, 16);
        p.setLayoutParams(ui.match(12));
        p.addView(ui.tv(title, 11, 0xFFC4B5FD, true));
        TextView b = ui.tv(big, 30, AMBER, true);
        b.setPadding(0, ui.dp(4), 0, ui.dp(2));
        p.addView(b);
        if (sub != null) p.addView(ui.tv(sub, 12.5f, 0xFFC4B5FD, false));
        for (String[] e : extras) {
            LinearLayout r = ui.row();
            r.setPadding(0, ui.dp(5), 0, ui.dp(5));
            r.addView(ui.tv(e[0], 13, 0xFFC4B5FD, false), ui.weight(1f));
            TextView v = ui.tv(e[1], 14, 0xFFFFFFFF, true);
            v.setGravity(Gravity.END);
            r.addView(v);
            p.addView(r);
        }
        out.addView(p);
    }

    private void soma() {
        double a = parseMinutes(h1.getText().toString()), b = parseMinutes(h2.getText().toString());
        if (a != a) { ui.toast("Hora no válida 1 (use hh:mm)"); return; }
        if (b != b) { ui.toast("Hora no válida 2 (use hh:mm)"); return; }
        double res = op == 0 ? a + b : a - b;
        String sinal = res < 0 ? "negativo" : "positivo";
        resultPanel(outSoma, op == 0 ? "SUMA" : "SUSTRACCIÓN", hm(res),
                "Resultado " + sinal + " " + "· en horas decimales:" + Ui.num(res / 60.0, 2) + " h",
                new String[]{"Hora 1", hm(a)}, new String[]{"Hora 2", hm(b)},
                new String[]{"Minutos totales", String.valueOf(Math.round(res))});
    }

    private void jornada() {
        double e = parseMinutes(ent.getText().toString()), s = parseMinutes(sai.getText().toString());
        double iv = Ui.parse(inter.getText().toString());
        if (iv != iv || iv < 0) iv = 0;
        if (e != e || s != s) { ui.toast("Horas no válidas (use hh:mm)"); return; }
        double dur = s - e;
        if (dur < 0) dur += 24 * 60;
        dur -= iv;
        if (dur < 0) { ui.toast("Descansos más largos que las horas de trabajo"); return; }
        resultPanel(outJornada, "TIEMPO TRABAJADO", hm(dur),
                "Horas decimales:" + Ui.num(dur / 60.0, 2) + " h",
                new String[]{"Prohibido", hm(e)}, new String[]{"Salida", hm(s)},
                new String[]{"Intervalo", String.valueOf(Math.round(iv)) + "mín."},
                new String[]{"dia sin descanso", hm(dur + iv)},
                new String[]{"Equivalente semanal (5 días)", hm(dur * 5)});
    }

    private static long[] parseDate(String s) {
        if (s == null) return null;
        String[] p = s.trim().split("/");
        if (p.length != 3) return null;
        try {
            int d = Integer.parseInt(p[0]), m = Integer.parseInt(p[1]), y = Integer.parseInt(p[2]);
            if (y < 1900 || y > 2200 || m < 1 || m > 12 || d < 1 || d > 31) return null;
            Calendar c = Calendar.getInstance(); c.setLenient(false); c.set(y, m - 1, d, 12, 0, 0); c.getTime();
            return new long[]{c.getTimeInMillis(), y, m, d};
        } catch (Exception e) { return null; }
    }

    private void dias() {
        long[] a = parseDate(d1.getText().toString()), b = parseDate(d2.getText().toString());
        if (a == null || b == null) { ui.toast("Fechas no válidas (dd/mm/aaaa)"); return; }
        boolean neg = b[0] < a[0];
        long start = Math.min(a[0], b[0]), end = Math.max(a[0], b[0]);
        long diff = Math.round((end - start) / 86400000.0);
        // dias uteis (seg-sex)
        long uteis = 0;
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(start);
        c.set(Calendar.HOUR_OF_DAY, 12);
        for (long k = 1; k <= diff; k++) {
            c.add(Calendar.DAY_OF_MONTH, 1);
            int dow = c.get(Calendar.DAY_OF_WEEK);
            if (dow != Calendar.SATURDAY && dow != Calendar.SUNDAY) uteis++;
        }
        Calendar c2 = Calendar.getInstance();
        if (diff == 0) {
            resultPanel(outDias, "DIFERENCIA ENTRE FECHAS", "0 días", "Ambas fechas son el mismo día.");
            return;
        }
        resultPanel(outDias, "DIFERENCIA ENTRE FECHAS", diff + (diff == 1 ? "día" : "días"),
                (neg ? "La fecha de finalización es anterior a la fecha de inicio." : "") + "Calendario:" + diff + "días calendario",
                new String[]{"Días calendario", String.valueOf(diff)},
                new String[]{"Días hábiles (aprox.)", String.valueOf(uteis)},
                new String[]{"Semanas + días", (diff / 7) + "sin. y" + (diff % 7) + " d"},
                new String[]{"Horas", String.valueOf(diff * 24)},
                new String[]{"Meses (promedio 30,44 días)", Ui.num(diff / 30.44, 1)});
    }
}
