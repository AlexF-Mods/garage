package io.github.alexf6.garage.upgrade;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** Repuesto que se monta con clic derecho sobre un vehículo (lo atiende la entidad). */
public class UpgradeItem extends Item {

    private final VehicleUpgrade upgrade;

    UpgradeItem(VehicleUpgrade upgrade, Properties properties) {
        super(properties);
        this.upgrade = upgrade;
    }

    public VehicleUpgrade upgrade() {
        return upgrade;
    }

    @SuppressWarnings("deprecation")
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> consumer, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, consumer, flag);
        consumer.accept(Component.translatable("item.garage." + upgrade.id() + ".tooltip").withStyle(ChatFormatting.GRAY));
        consumer.accept(Component.translatable("item.garage.upgrade.how").withStyle(ChatFormatting.DARK_GRAY));
    }
}
