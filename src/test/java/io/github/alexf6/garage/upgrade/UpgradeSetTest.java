package io.github.alexf6.garage.upgrade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.alexf6.garage.physics.VehicleInput;
import io.github.alexf6.garage.physics.VehiclePhysics;
import io.github.alexf6.garage.physics.VehicleTuning;
import java.util.List;
import org.junit.jupiter.api.Test;

class UpgradeSetTest {

    private static final UpgradeSet ALL = new UpgradeSet(-1);
    private static final List<VehicleTuning> TUNINGS = List.of(VehicleTuning.WILLYS, VehicleTuning.ENDURO,
            VehicleTuning.MOTOCARRO, VehicleTuning.MOTOCARGUERO, VehicleTuning.CHIVA, VehicleTuning.TWINGO, VehicleTuning.CHALUPA);

    private static UpgradeSet only(VehicleUpgrade upgrade) {
        return UpgradeSet.NONE.with(upgrade);
    }

    /** Los ids y su orden están en los mundos guardados y en la red: este test falla si alguien los cambia. */
    @Test
    void losIdsNoCambian() {
        assertEquals(List.of("motor_reforzado", "tanque_grande", "baul_ampliado", "llantas_taco"), ALL.ids());
        assertEquals(ALL, UpgradeSet.ofIds(ALL.ids()));
        assertEquals(only(VehicleUpgrade.TANQUE_GRANDE), UpgradeSet.ofIds(List.of("tanque_grande", "turbo_de_otra_version")));
    }

    @Test
    void ponerUnaDosVecesEsIgualQueUna() {
        UpgradeSet once = only(VehicleUpgrade.MOTOR_REFORZADO);
        assertEquals(once, once.with(VehicleUpgrade.MOTOR_REFORZADO));
        assertTrue(once.has(VehicleUpgrade.MOTOR_REFORZADO));
        assertFalse(once.has(VehicleUpgrade.LLANTAS_TACO));
    }

    @Test
    void elBaulCreceDosFilasSinPasarDelTope() {
        UpgradeSet trunk = only(VehicleUpgrade.BAUL_AMPLIADO);
        assertEquals(3, trunk.rows(1));
        assertEquals(6, trunk.rows(4));
        assertEquals(6, trunk.rows(5));
        assertEquals(6, trunk.rows(6));
        assertEquals(4, UpgradeSet.NONE.rows(4));
    }

    @Test
    void elTanqueDobla() {
        assertEquals(24000, only(VehicleUpgrade.TANQUE_GRANDE).maxFuel(12000));
        assertEquals(12000, UpgradeSet.NONE.maxFuel(12000));
    }

    @Test
    void soloSePonenLasQueSirven() {
        assertFalse(VehicleUpgrade.BAUL_AMPLIADO.fits(6, false, true), "un baúl de 54 ya no crece");
        assertFalse(VehicleUpgrade.LLANTAS_TACO.fits(4, true, true), "una lancha no lleva llantas");
        assertTrue(only(VehicleUpgrade.MOTOR_REFORZADO).with(VehicleUpgrade.TANQUE_GRANDE).isComplete(6, true, true));
        assertFalse(only(VehicleUpgrade.MOTOR_REFORZADO).with(VehicleUpgrade.TANQUE_GRANDE).isComplete(6, false, true));
        assertFalse(UpgradeSet.NONE.isComplete(6, true, true));
    }

    @Test
    void elManejoMejoradoSiempreEsValido() {
        for (VehicleTuning tuning : TUNINGS) assertNull(ALL.apply(tuning).firstInvalid());
        double[] limits = VehicleTuning.WILLYS.toArray();
        limits[0] = limits[1] = VehicleTuning.SPEED_LIMIT;
        limits[2] = limits[3] = limits[4] = limits[5] = VehicleTuning.ACCEL_LIMIT;
        assertNull(ALL.apply(VehicleTuning.fromArray(limits)).firstInvalid());
        assertSame(VehicleTuning.CHIVA, UpgradeSet.NONE.with(VehicleUpgrade.TANQUE_GRANDE).apply(VehicleTuning.CHIVA));
    }

    @Test
    void conMotorLlegaMasLejosEnElMismoTiempo() {
        for (VehicleTuning tuning : TUNINGS) {
            double stock = distance(tuning, 100);
            double tuned = distance(only(VehicleUpgrade.MOTOR_REFORZADO).apply(tuning), 100);
            assertTrue(tuned > stock * 1.15, stock + " -> " + tuned);
        }
    }

    @Test
    void conLlantasFrenaEnMenosEspacio() {
        for (VehicleTuning tuning : TUNINGS) {
            double stock = brakingDistance(tuning);
            double tuned = brakingDistance(only(VehicleUpgrade.LLANTAS_TACO).apply(tuning));
            assertTrue(tuned < stock * 0.75, stock + " -> " + tuned);
        }
    }

    private static double distance(VehicleTuning tuning, int ticks) {
        double speed = 0;
        double total = 0;
        for (int i = 0; i < ticks; i++) {
            speed = VehiclePhysics.nextSpeed(speed, new VehicleInput(1, 0, false), true, true, false, tuning);
            total += speed;
        }
        return total;
    }

    private static double brakingDistance(VehicleTuning tuning) {
        double speed = tuning.maxSpeed();
        double total = 0;
        for (int i = 0; i < 200 && speed > 0; i++) {
            speed = Math.max(0, VehiclePhysics.nextSpeed(speed, new VehicleInput(-1, 0, false), true, true, false, tuning));
            total += speed;
        }
        return total;
    }
}
