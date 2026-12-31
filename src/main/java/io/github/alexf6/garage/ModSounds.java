package io.github.alexf6.garage;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/**
 * Sonidos propios del mod: por cada tipo de motor, dos bucles (ralentí y marcha) y una bocina. Los archivos y sus
 * subtítulos están en {@code sounds.json}. Los motores no llevan subtítulo a propósito: su bucle arranca en silencio
 * al cargar el vehículo, así que el juego lo anunciaría con el motor apagado.
 */
public final class ModSounds {

    /** Los tres sonidos de un tipo de motor. */
    public record Voice(SoundEvent idle, SoundEvent drive, SoundEvent horn) {}

    private static final List<SoundEvent> ALL = new ArrayList<>();

    public static final Voice JEEP = voice("jeep");
    public static final Voice MOTORCYCLE = voice("motorcycle");
    /** Motor pequeño de tres ruedas: lo comparten el motocarro y el motocarguero. */
    public static final Voice THREE_WHEELER = voice("three_wheeler");
    public static final Voice CHIVA = voice("chiva");
    public static final Voice TWINGO = voice("twingo");
    public static final Voice CHALUPA = voice("chalupa");

    /** La bicicleta no tiene motor: solo el piñón al rodar y el timbre. */
    public static final SoundEvent BICYCLE_ROLL = event("engine.bicycle.roll");
    public static final SoundEvent BICYCLE_BELL = event("horn.bicycle");

    private ModSounds() {}

    private static Voice voice(String name) {
        return new Voice(event("engine." + name + ".idle"), event("engine." + name + ".drive"), event("horn." + name));
    }

    private static SoundEvent event(String path) {
        SoundEvent event = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(GarageMod.MOD_ID, path));
        ALL.add(event);
        return event;
    }

    /** Todos los sonidos del mod, en el orden en que se registran. */
    public static List<SoundEvent> all() {
        return List.copyOf(ALL);
    }

    /** Se llama una sola vez desde {@code GarageMod.onInitialize}. */
    static void register() {
        for (SoundEvent event : ALL) Registry.register(BuiltInRegistries.SOUND_EVENT, event.location(), event);
    }
}
