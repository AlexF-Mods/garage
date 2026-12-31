package io.github.alexf6.garage.physics;

/**
 * Mezcla de los dos bucles de un motor (ralentí y marcha) según la velocidad. Funciones puras y {@code O(1)};
 * {@code ratio} es la velocidad como fracción de la máxima y se acota a {@code [0, 1]} (NaN cuenta como 0).
 */
public final class EngineMix {

    /** Fracción de la velocidad máxima desde la que solo se oye el bucle de marcha. */
    public static final double FULL_DRIVE_RATIO = 0.35;

    private static final double IDLE_VOLUME = 0.45; // volumen en ralentí respecto al de la velocidad máxima
    private static final double IDLE_RISE = 0.5;    // cuánto sube el tono del ralentí antes de apagarse
    private static final double DRIVE_START = 0.7;  // tono de la marcha al arrancar, respecto al del ralentí

    private EngineMix() {}

    /** Volumen del bucle de ralentí (0 a 1): entero detenido y nulo desde {@link #FULL_DRIVE_RATIO}. */
    public static double idleGain(double ratio) {
        return loudness(ratio) * Math.cos(blend(ratio) * Math.PI / 2);
    }

    /** Volumen del bucle de marcha (0 a 1). Con el de ralentí mantiene la potencia: el cruce no tiene bache. */
    public static double driveGain(double ratio) {
        return loudness(ratio) * Math.sin(blend(ratio) * Math.PI / 2);
    }

    /** Tono del bucle de ralentí: {@code idlePitch} detenido y algo más agudo al ganar velocidad. */
    public static double idlePitch(double ratio, double idlePitch) {
        return idlePitch * (1 + IDLE_RISE * blend(ratio));
    }

    /** Tono del bucle de marcha: sube de forma lineal hasta {@code topPitch} a velocidad máxima. */
    public static double drivePitch(double ratio, double idlePitch, double topPitch) {
        double start = idlePitch * DRIVE_START;
        return start + (topPitch - start) * clamp(ratio);
    }

    private static double loudness(double ratio) {
        return IDLE_VOLUME + (1 - IDLE_VOLUME) * clamp(ratio);
    }

    private static double blend(double ratio) {
        return clamp(ratio / FULL_DRIVE_RATIO);
    }

    private static double clamp(double value) {
        return value > 0 ? Math.min(value, 1) : 0; // NaN > 0 es falso
    }
}
