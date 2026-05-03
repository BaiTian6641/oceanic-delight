package dev.createdelight.oceanicdelight.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Marker mix-in: adds a single translatable tooltip line in a chosen colour. */
public class TooltipConsumableItem extends Item {
    private final String translationKey;
    private final ChatFormatting colour;

    public TooltipConsumableItem(Properties props, String translationKey, ChatFormatting colour) {
        super(props);
        this.translationKey = translationKey;
        this.colour = colour;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable(translationKey).withStyle(colour));
    }
}
