package com.example.pedaleo;

/** Separa el tiempo en movimiento entre pedaleo e inercia. Sin dependencias de Android. */
final class Tracker {
    static final double MIN_SPEED = 0.8;   // m/s (~3 km/h): por debajo se considera parado
    double last = -1, pedal, coast, strokes;

    synchronized void add(double elapsed, Double speed, Double cadence, Double power) {
        if (elapsed < last) { pedal = coast = strokes = 0; last = -1; }
        double dt = last < 0 ? 0 : elapsed - last;
        last = elapsed;
        if (dt <= 0 || dt > 5) return;   // huecos largos: no se inventan
        // Menos de 20 rpm o 0 vatios: no hay pedaleo efectivo.
        if (cadence != null && cadence >= 20 && (power == null || power > 0)) {
            pedal += dt; strokes += cadence * dt / 60;
        } else if ((cadence != null || power != null || strokes > 0)
                && speed != null && speed > MIN_SPEED) coast += dt;
    }
}
