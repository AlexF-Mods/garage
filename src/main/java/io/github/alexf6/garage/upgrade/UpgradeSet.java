package io.github.alexf6.garage.upgrade;

import io.github.alexf6.garage.physics.VehicleTuning;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Mejoras montadas en un vehículo y lo que cambian. Inmutable, sin dependencias de Minecraft; todo es O(número de
 * mejoras).
 *
 * @param mask un bit por mejora; los bits desconocidos se descartan
 */
public record UpgradeSet(int mask) {

    public static final UpgradeSet NONE = new UpgradeSet(0);

    /** Filas del cofre más grande que sabe mostrar el juego. */
    public static final int MAX_ROWS = 6;

    static final int EXTRA_ROWS = 2;
    static final int FUEL_FACTOR = 2;
    static final double SPEED_FACTOR = 1.2;
    static final double ACCEL_FACTOR = 1.35;
    static final double BRAKE_FACTOR = 1.6;
    static final double HANDBRAKE_FACTOR = 1.4;
    static final double GRIP_FACTOR = 0.6; // velocidad lateral que se conserva: menos es más agarre
    static final double FAST_STEER_FACTOR = 1.25;

    private static final int KNOWN = (1 << VehicleUpgrade.values().length) - 1;

    public UpgradeSet {
        mask &= KNOWN;
    }

    /** Las mejoras con esos ids; los que no existan se ignoran. */
    public static UpgradeSet ofIds(Collection<String> ids) {
        UpgradeSet result = NONE;
        for (VehicleUpgrade upgrade : VehicleUpgrade.values()) {
            if (ids.contains(upgrade.id())) result = result.with(upgrade);
        }
        return result;
    }

    public List<String> ids() {
        return list().stream().map(VehicleUpgrade::id).toList();
    }

    public List<VehicleUpgrade> list() {
        List<VehicleUpgrade> result = new ArrayList<>();
        for (VehicleUpgrade upgrade : VehicleUpgrade.values()) {
            if (has(upgrade)) result.add(upgrade);
        }
        return result;
    }

    public boolean isEmpty() {
        return mask == 0;
    }

    public boolean has(VehicleUpgrade upgrade) {
        return (mask & upgrade.bit()) != 0;
    }

    public UpgradeSet with(VehicleUpgrade upgrade) {
        return new UpgradeSet(mask | upgrade.bit());
    }

    /** Si ya lleva todas las que le sirven a un vehículo así (ver {@link VehicleUpgrade#fits}). */
    public boolean isComplete(int baseRows, boolean watercraft, boolean motorized) {
        for (VehicleUpgrade upgrade : VehicleUpgrade.values()) {
            if (!has(upgrade) && upgrade.fits(baseRows, watercraft, motorized)) return false;
        }
        return true;
    }

    /** Filas del baúl, con el tope de {@link #MAX_ROWS}. */
    public int rows(int baseRows) {
        return has(VehicleUpgrade.BAUL_AMPLIADO) ? Math.min(baseRows + EXTRA_ROWS, MAX_ROWS) : baseRows;
    }

    /** Ticks de acelerador con el tanque lleno. */
    public int maxFuel(int base) {
        return has(VehicleUpgrade.TANQUE_GRANDE) ? base * FUEL_FACTOR : base;
    }

    /** El manejo con las mejoras puestas, siempre dentro de los límites de {@link VehicleTuning}. */
    public VehicleTuning apply(VehicleTuning t) {
        boolean engine = has(VehicleUpgrade.MOTOR_REFORZADO);
        boolean tires = has(VehicleUpgrade.LLANTAS_TACO);
        if (!engine && !tires) return t;
        double speed = engine ? SPEED_FACTOR : 1.0;
        double accel = engine ? ACCEL_FACTOR : 1.0;
        return new VehicleTuning(
                Math.min(t.maxSpeed() * speed, VehicleTuning.SPEED_LIMIT),
                Math.min(t.maxReverse() * speed, VehicleTuning.SPEED_LIMIT),
                Math.min(t.accel() * accel, VehicleTuning.ACCEL_LIMIT),
                Math.min(t.reverseAccel() * accel, VehicleTuning.ACCEL_LIMIT),
                Math.min(t.brake() * (tires ? BRAKE_FACTOR : 1.0), VehicleTuning.ACCEL_LIMIT),
                Math.min(t.handbrake() * (tires ? HANDBRAKE_FACTOR : 1.0), VehicleTuning.ACCEL_LIMIT),
                t.rollingFriction(), t.airDrag(), t.waterDrag(), t.wheelBase(), t.maxSteerLow(),
                // Nunca más que el giro a baja velocidad: el volante no se abre al acelerar
                tires ? Math.max(t.maxSteerHigh(), Math.min(t.maxSteerHigh() * FAST_STEER_FACTOR, t.maxSteerLow()))
                        : t.maxSteerHigh(),
                t.steerRate(),
                t.grip() * (tires ? GRIP_FACTOR : 1.0), t.driftGrip(), t.driftYawBoost());
    }
}
