package io.github.alexf6.garage.upgrade;

import com.mojang.serialization.Codec;
import io.github.alexf6.garage.GarageMod;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

/** Registra un ítem por {@link VehicleUpgrade} y el componente que guarda en el ítem del vehículo las que lleva. */
public final class ModUpgrades {

    /** Se guardan por id, no como número: agregar una mejora no cambia las de los mundos que ya existen. */
    public static final Codec<UpgradeSet> CODEC = Codec.STRING.listOf().xmap(UpgradeSet::ofIds, UpgradeSet::ids);

    public static final DataComponentType<UpgradeSet> COMPONENT = DataComponentType.<UpgradeSet>builder()
            .persistent(CODEC)
            .networkSynchronized(ByteBufCodecs.VAR_INT.map(UpgradeSet::new, UpgradeSet::mask))
            .build();

    // Se asigna una sola vez en register(); después solo se lee
    private static volatile Map<VehicleUpgrade, Item> items = Map.of();

    public static void register() {
        Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id("upgrades"), COMPONENT);
        Map<VehicleUpgrade, Item> result = new EnumMap<>(VehicleUpgrade.class);
        for (VehicleUpgrade upgrade : VehicleUpgrade.values()) {
            ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(upgrade.id()));
            result.put(upgrade, Registry.register(BuiltInRegistries.ITEM, key,
                    new UpgradeItem(upgrade, new Item.Properties().stacksTo(16).setId(key))));
        }
        items = Collections.unmodifiableMap(result);
    }

    /** Los ítems, en el orden de {@link VehicleUpgrade}. */
    public static Iterable<Item> items() {
        return items.values();
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(GarageMod.MOD_ID, path);
    }

    private ModUpgrades() {}
}
