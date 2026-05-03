package dev.createdelight.oceanicdelight.item;

import java.util.function.Consumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Food item that leaves a bowl in the inventory when eaten (16-stack by convention).
 * The upstream MCreator project produced one subclass per dish; this class takes the
 * optional post-consume side effect as a constructor argument so each dish is one line
 * in {@code ModItems}.
 */
public class BowlFoodItem extends Item {
    private final Consumer<LivingEntity> onConsume;

    public BowlFoodItem(Properties props) {
        this(props, entity -> {});
    }

    public BowlFoodItem(Properties props, Consumer<LivingEntity> onConsume) {
        super(props.craftRemainder(Items.BOWL));
        this.onConsume = onConsume;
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
