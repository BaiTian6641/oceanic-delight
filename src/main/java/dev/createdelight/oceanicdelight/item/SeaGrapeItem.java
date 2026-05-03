package dev.createdelight.oceanicdelight.item;

import java.util.List;
import dev.createdelight.oceanicdelight.block.SeaGrapePlantBlock;
import dev.createdelight.oceanicdelight.registry.ModBlocks;
import dev.createdelight.oceanicdelight.registry.ModEffects;
import dev.createdelight.oceanicdelight.registry.ModFoods;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Consumable that also acts as a placement item for the sea grape plant. Right-clicking
 * a block tries to place a waterlogged {@link SeaGrapePlantBlock} in the water column
 * above; eating gives the Instant Breath effect.
 */
public class SeaGrapeItem extends Item {
    private static final String TOOLTIP_KEY = "item.oceanic_delight.sea_grape.tooltip";

    public SeaGrapeItem() {
        super(new Properties().stacksTo(64).food(ModFoods.SEA_GRAPE));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 16;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide()) {
            entity.addEffect(new MobEffectInstance(ModEffects.INSTANT_BREATH, 1, 0));
        }
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        InteractionResult parent = super.useOn(context);
        InteractionResult placed = tryPlant(context);
        return placed == InteractionResult.SUCCESS ? placed : parent;
    }

    private static InteractionResult tryPlant(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        Level level = context.getLevel();
        BlockPos target = context.getClickedPos().above();
        BlockState currentAbove = level.getBlockState(target);
        BlockState plantDefault = ModBlocks.SEA_GRAPE_PLANT.get().defaultBlockState();
        if (!plantDefault.canSurvive(level, target)) return InteractionResult.FAIL;
        if (currentAbove.getBlock() == ModBlocks.SEA_GRAPE_PLANT.get()) return InteractionResult.FAIL;
        if (currentAbove.getBlock() == Blocks.KELP || currentAbove.getBlock() == Blocks.KELP_PLANT) return InteractionResult.FAIL;
        if (currentAbove.hasProperty(BlockStateProperties.WATERLOGGED)
                && currentAbove.getValue(BlockStateProperties.WATERLOGGED)) {
            return InteractionResult.FAIL;
        }

        level.setBlock(target, plantDefault.setValue(BlockStateProperties.WATERLOGGED, true), 3);
        boolean creative = player instanceof ServerPlayer sp && sp.gameMode.getGameModeForPlayer() == GameType.CREATIVE;
        if (!creative) context.getItemInHand().shrink(1);

        SoundEvent place = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("block.wet_grass.place"));
        if (place != null) {
            if (!level.isClientSide()) {
                level.playSound(null, target, place, SoundSource.BLOCKS, 1.0f, 1.0f);
            } else {
                level.playLocalSound(target.getX(), target.getY(), target.getZ(), place, SoundSource.BLOCKS, 1.0f, 1.0f, false);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable(TOOLTIP_KEY).withStyle(ChatFormatting.AQUA));
    }
}
