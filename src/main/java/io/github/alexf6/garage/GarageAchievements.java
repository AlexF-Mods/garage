package io.github.alexf6.garage;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/** Entrega los logros que el juego no detecta solo. Los demás son datos: {@code data/garage/advancement}. */
final class GarageAchievements {

    private static final String CRITERION = "done";

    /** Si el logro no existe (un datapack puede quitarlo) no pasa nada. */
    static void award(ServerPlayer player, String name) {
        AdvancementHolder advancement = player.level().getServer().getAdvancements()
                .get(Identifier.fromNamespaceAndPath(GarageMod.MOD_ID, name));
        if (advancement != null) player.getAdvancements().award(advancement, CRITERION);
    }

    private GarageAchievements() {}
}
