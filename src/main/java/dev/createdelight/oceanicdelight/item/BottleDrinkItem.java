package dev.createdelight.oceanicdelight.item;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Drink item that leaves a glass bottle in the inventory when consumed. */
public class BottleDrinkItem extends Item {
    private final Consumer<LivingEntity> onConsume;
    private final String tooltipKey;
    private final ChatFormatting tooltipColour;

    public BottleDrinkItem(Properties props) {
        this(props, entity -> {}, null, null);
    }

    public BottleDrinkItem(Properties props, Consumer<LivingEntity> onConsume) {
        this(props, onConsume, null, null);
    }

    public BottleDrinkItem(Properties props, Consumer<LivingEntity> onConsume, String tooltipKey, ChatFormatting tooltipColour) {
        super(props.craftRemainder(Items.GLASS_BOTTLE));
        this.onConsume = onConsume;
        this.tooltipKey = tooltipKey;
        this.tooltipColour = tooltipColour;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        if (tooltipKey != null) {
            Component line = Component.translatable(tooltipKey);
            tooltip.add(tooltipColour != null ? line.copy().withStyle(tooltipColour) : line);
        }
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 32;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide()) {
            onConsume.accept(entity);
        }
        ItemStack result = super.finishUsingItem(stack, level, entity);
        ItemStack container = stack.getCraftingRemainingItem();
        if (entity instanceof Player player && !player.getAbilities().instabuild) {
            if (result.isEmpty()) return container;
            if (!container.isEmpty() && !player.getInventory().add(container)) {
                player.drop(container, false);
            }
        }
        return result;
    }
}
