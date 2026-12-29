package com.example.pedaleo;

import android.content.SharedPreferences;
import android.util.TypedValue;
import android.widget.RemoteViews;
import com.xcadey.sdk.*;
import com.xcadey.sdk.RideMetrics.Metric;
import java.util.EnumSet;
import java.util.Locale;

public final class RideExtension extends XcadeyExtension {
    private static final Locale ES = new Locale("es", "ES");
    private final Tracker t = new Tracker();

    @Override protected String extensionId() { return "pedaleo-real"; }

    /** El host lo abre al grabar, aunque la pantalla no esté visible: aquí se acumula. */
    @Override protected Runnable startFit(FitRideWriter writer) {
        SharedPreferences p = getSharedPreferences("ride", MODE_PRIVATE);
        synchronized (t) {
            t.last = p.getFloat("last", -1);
            t.pedal = p.getFloat("pedal", 0);
            t.coast = p.getFloat("coast", 0);
            t.strokes = p.getFloat("strokes", 0);
        }
        XcadeySystem system = new XcadeySystem(this);
        system.connect(new XcadeySystem.Listener() {
            @Override public void onStatus(XcadeySystem.Status status) {}
            @Override public void onRideState(RideState state) {}
        }, new LiveRideListener() {
            @Override public void onMetrics(RideMetrics m) {
                Double elapsed = m.get(Metric.ELAPSED_SECONDS);
                if (elapsed == null) return;
                t.add(elapsed, m.get(Metric.SPEED_METERS_PER_SECOND), m.get(Metric.CADENCE_RPM),
                        m.get(Metric.POWER_WATTS));
                p.edit().putFloat("last", (float) t.last).putFloat("pedal", (float) t.pedal)
                        .putFloat("coast", (float) t.coast).putFloat("strokes", (float) t.strokes).apply();
            }
        }, EnumSet.of(LiveRideListener.Event.METRICS));
        return () -> { system.disconnect(); p.edit().clear().apply(); };
    }

    @Override protected FieldValue evaluateField(String id, RideMetrics m, FieldViewConfig c) {
        if (!"dashboard".equals(id)) return null;
        boolean demo = c.isPreview();
        Double cad = demo ? Double.valueOf(92) : m.get(Metric.CADENCE_RPM);
        Double v = demo ? Double.valueOf(31.4 / 3.6) : m.get(Metric.SPEED_METERS_PER_SECOND);
        Double avg = demo ? Double.valueOf(29.8 / 3.6) : m.get(Metric.AVERAGE_SPEED_METERS_PER_SECOND);
        Double dist = demo ? Double.valueOf(36800) : m.get(Metric.DISTANCE_METERS);
        Double time = demo ? Double.valueOf(4440) : m.get(Metric.ELAPSED_SECONDS);
        double pedal, coast, strokes;
        synchronized (t) {
            pedal = demo ? 3735 : t.pedal;
            coast = demo ? 705 : t.coast;
            strokes = demo ? 5540 : t.strokes;
        }
        boolean data = pedal + coast > 0;
        int pct = data ? (int) Math.round(100 * pedal / (pedal + coast)) : 0;

        RemoteViews r = new RemoteViews(getPackageName(), R.layout.field);
        r.setTextViewText(R.id.cadence, num("%.0f", cad, 1));
        r.setTextViewText(R.id.badge, data ? pct + "% PED." : "--% PED.");
        r.setTextViewText(R.id.pedal, data ? clock(pedal) + " (" + pct + "%)" : "--");
        r.setTextViewText(R.id.coast, data ? clock(coast) + " (" + (100 - pct) + "%)" : "--");
        r.setProgressBar(R.id.pedalBar, 100, pct, false);
        r.setProgressBar(R.id.coastBar, 100, data ? 100 - pct : 0, false);

        r.setTextViewText(R.id.speed, num("%.1f", v, 3.6));
        String media = "MEDIA " + num("%.1f", avg, 3.6);
        boolean night = isNight(m);
        int main = night ? 0xFFFFFFFF : 0xFF000000;
        int soft = night ? 0xFFC4C4CC : 0xFF3C3C43;
        int green = night ? 0xFF30DC6E : 0xFF06752F;
        int blue = night ? 0xFF8FBCE8 : 0xFF17518C;
        r.setInt(R.id.root, "setBackgroundColor", night ? 0xFF000000 : 0xFFFFFFFF);
        paint(r, main, R.id.cadence, R.id.speed, R.id.pedal, R.id.coast, R.id.real, R.id.strokes, R.id.footer);
        paint(r, soft, R.id.l1, R.id.u, R.id.l4, R.id.l5);
        paint(r, green, R.id.badge, R.id.l2);
        paint(r, blue, R.id.l3);
        int color = soft;
        if (v != null && avg != null) {
            double diff = (v - avg) * 3.6;
            if (Math.abs(diff) >= 0.1) {
                color = diff > 0 ? green : night ? 0xFFFF6B63 : 0xFFB3140C;
                media += (diff > 0 ? "  ▲ +" : "  ▼ ") + String.format(ES, "%.1f", diff);
            }
        }
        r.setTextViewText(R.id.average, media);
        r.setTextColor(R.id.average, color);
        int max = (int) Math.max(1, Math.max(v == null ? 0 : v, avg == null ? 0 : avg) * 450);
        r.setProgressBar(R.id.speedBar, max, v == null ? 0 : (int) (v * 360), false);
        r.setProgressBar(R.id.avgBar, max, avg == null ? 0 : (int) (avg * 360), false);

        r.setTextViewText(R.id.real, pedal > 0 ? String.format(ES, "%.0f", strokes * 60 / pedal) : "--");
        r.setTextViewText(R.id.strokes, data ? String.format(ES, "%,d", Math.round(strokes)) : "--");
        // DIAGNÓSTICO temporal: datos tal como llegan (-- = no llega).
        r.setTextViewText(R.id.footer, "cad " + num("%.0f", cad, 1)
                + "  W " + num("%.0f", m.get(Metric.POWER_WATTS), 1)
                + "  v " + num("%.0f", v, 3.6));

        // Escala el diseño de 432x576 al hueco que dé el ciclocomputador.
        if (c.widthPx() > 0 && c.heightPx() > 0) {
            float s = Math.min(c.widthPx() / 432f, c.heightPx() / 576f);
            size(r, s, 128, R.id.cadence);
            size(r, s, 110, R.id.speed);
            size(r, s, 62, R.id.real, R.id.strokes);
            size(r, s, 36, R.id.badge);
            size(r, s, 34, R.id.pedal, R.id.coast, R.id.footer);
            size(r, s, 32, R.id.average);
            size(r, s, 24, R.id.l1, R.id.u, R.id.l2, R.id.l3, R.id.l4, R.id.l5);
        }
        return FieldValue.graphic(r);
    }

    /** Noche antes del amanecer o tras el atardecer; sin esos datos, el tema de Android. */
    private boolean isNight(RideMetrics m) {
        Double now = m.get(Metric.LOCAL_CLOCK_SECONDS);
        Double up = m.get(Metric.SUNRISE_LOCAL_SECONDS);
        Double down = m.get(Metric.SUNSET_LOCAL_SECONDS);
        if (now != null && up != null && down != null) return now < up || now > down;
        return (getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }
    private static void paint(RemoteViews r, int color, int... ids) {
        for (int id : ids) r.setTextColor(id, color);
    }
    private static void size(RemoteViews r, float s, int px, int... ids) {
        for (int id : ids) r.setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_PX, px * s);
    }
    private static String num(String f, Double v, double k) {
        return v == null ? "--" : String.format(ES, f, v * k);
    }
    private static String clock(double s) {
        long n = Math.round(s);
        return String.format(ES, "%d:%02d:%02d", n / 3600, n / 60 % 60, n % 60);
    }
}
