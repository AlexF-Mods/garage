package io.github.alexf6.garage.upgrade;

/**
 * Mejoras que se le montan a un vehículo. El nombre en minúsculas es a la vez el id del ítem y lo que se guarda en el
 * mundo, así que no se puede cambiar; el orden tampoco, porque es el bit con el que se sincroniza.
 */
public enum VehicleUpgrade {
    /** Más velocidad máxima y más arranque. */
    MOTOR_REFORZADO,
    /** El doble de combustible. */
    TANQUE_GRANDE,
    /** Dos filas más de baúl. */
    BAUL_AMPLIADO,
    /** Frena en menos espacio, derrapa menos y gira más cerrado a velocidad alta. */
    LLANTAS_TACO;

    private final String id = name().toLowerCase(java.util.Locale.ROOT);

    public String id() {
        return id;
    }

    int bit() {
        return 1 << ordinal();
    }

    /**
     * Si le sirve de algo a un vehículo.
     *
     * @param baseRows   filas de baúl que trae de fábrica
     * @param watercraft si es una embarcación, que no lleva llantas
     * @param motorized  si lleva motor y tanque
     */
    public boolean fits(int baseRows, boolean watercraft, boolean motorized) {
        return switch (this) {
            case MOTOR_REFORZADO, TANQUE_GRANDE -> motorized;
            case BAUL_AMPLIADO -> baseRows < UpgradeSet.MAX_ROWS;
            case LLANTAS_TACO -> !watercraft;
        };
    }
}
