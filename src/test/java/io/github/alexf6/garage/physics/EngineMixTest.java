package io.github.alexf6.garage.physics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EngineMixTest {

    private static final double EPS = 1e-9;

    @Test
    void detenidoSoloSuenaElRalenti() {
        assertTrue(EngineMix.idleGain(0) > 0.2);
        assertEquals(0, EngineMix.driveGain(0), EPS);
        assertEquals(0.9, EngineMix.idlePitch(0, 0.9), EPS);
    }

    @Test
    void desdeElFinDelCruceSoloSuenaLaMarcha() {
        for (double ratio : new double[] {EngineMix.FULL_DRIVE_RATIO, 0.6, 1}) {
            assertEquals(0, EngineMix.idleGain(ratio), EPS);
            assertTrue(EngineMix.driveGain(ratio) > 0.4);
        }
        assertEquals(1, EngineMix.driveGain(1), EPS);
        assertEquals(1.4, EngineMix.drivePitch(1, 0.9, 1.4), EPS);
    }

    @Test
    void alAcelerarNiElVolumenTotalNiLosTonosBajan() {
        double power = 0, idle = 0, drive = 0;
        for (int i = 0; i <= 100; i++) {
            double r = i / 100.0;
            double nextPower = Math.hypot(EngineMix.idleGain(r), EngineMix.driveGain(r));
            assertTrue(nextPower >= power - EPS, "volumen en " + r);
            assertTrue(EngineMix.idlePitch(r, 1) >= idle, "ralentí en " + r);
            assertTrue(EngineMix.drivePitch(r, 1, 1.3) >= drive, "marcha en " + r);
            power = nextPower;
            idle = EngineMix.idlePitch(r, 1);
            drive = EngineMix.drivePitch(r, 1, 1.3);
        }
    }

    @Test
    void lasVelocidadesImposiblesSeAcotan() {
        for (double low : new double[] {-1, Double.NaN, Double.NEGATIVE_INFINITY}) {
            assertEquals(EngineMix.idleGain(0), EngineMix.idleGain(low), EPS);
            assertEquals(0, EngineMix.driveGain(low), EPS);
        }
        assertEquals(1, EngineMix.driveGain(5), EPS);
        assertEquals(1.4, EngineMix.drivePitch(5, 0.9, 1.4), EPS);
    }
}
