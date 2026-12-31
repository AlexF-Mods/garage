package io.github.alexf6.garage.client;

import io.github.alexf6.garage.MotorVehicleEntity;
import io.github.alexf6.garage.VehicleSpec;
import io.github.alexf6.garage.config.ClientConfig;
import io.github.alexf6.garage.physics.EngineMix;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

/**
 * Un bucle del motor de un vehículo, solo en el cliente y sin paquetes. Cada vehículo tiene dos, el de ralentí y el
 * de marcha: siguen al vehículo y {@link EngineMix} pasa de uno a otro y sube el tono con la velocidad.
 * Arranca en silencio al cargar la entidad y se oye mientras haya conductor y combustible (ambos sincronizados).
 */
public class EngineSound extends AbstractTickableSoundInstance {

    /** Cuál de los dos bucles del motor es. */
    public enum Loop {
        IDLE {
            @Override
            SoundEvent sound(VehicleSpec.Engine engine) {
                return engine.idle();
            }

            @Override
            double gain(double ratio) {
                return EngineMix.idleGain(ratio);
            }

            @Override
            double pitch(double ratio, VehicleSpec.Engine engine) {
                return EngineMix.idlePitch(ratio, engine.idlePitch());
            }
        },
        DRIVE {
            @Override
            SoundEvent sound(VehicleSpec.Engine engine) {
                return engine.drive();
            }

            @Override
            double gain(double ratio) {
                return EngineMix.driveGain(ratio);
            }

            @Override
            double pitch(double ratio, VehicleSpec.Engine engine) {
                return EngineMix.drivePitch(ratio, engine.idlePitch(), engine.topPitch());
            }
        };

        abstract SoundEvent sound(VehicleSpec.Engine engine);

        abstract double gain(double ratio);

        abstract double pitch(double ratio, VehicleSpec.Engine engine);
    }

    private final MotorVehicleEntity vehicle;
    private final Loop loop;

    public EngineSound(MotorVehicleEntity vehicle, Loop loop) {
        super(loop.sound(vehicle.spec().engine()), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.vehicle = vehicle;
        this.loop = loop;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0F;
        this.pitch = (float) loop.pitch(0, vehicle.spec().engine());
        follow();
    }

    @Override
    public boolean canPlaySound() {
        return !this.vehicle.isSilent();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        if (this.vehicle.isRemoved()) {
            stop();
            return;
        }
        follow();

        double ratio = this.vehicle.speedRatio();
        float targetVolume = this.vehicle.isEngineRunning()
                ? (float) (ClientConfig.get().engineVolume() * this.loop.gain(ratio))
                : 0.0F;
        // Suavizado: el motor no se prende ni cambia de tono de golpe
        this.volume = Mth.lerp(0.2F, this.volume, targetVolume);
        this.pitch = Mth.lerp(0.2F, this.pitch, (float) this.loop.pitch(ratio, this.vehicle.spec().engine()));
    }

    private void follow() {
        this.x = this.vehicle.getX();
        this.y = this.vehicle.getY();
        this.z = this.vehicle.getZ();
    }
}
