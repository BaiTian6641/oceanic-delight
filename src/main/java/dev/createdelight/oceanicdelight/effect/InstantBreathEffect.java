package dev.createdelight.oceanicdelight.effect;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** One-tick effect that refills the air supply and plays a bubble sound. */
public class InstantBreathEffect extends MobEffect {
    public InstantBreathEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x66CCFF);
    }

    @Override
    public boolean isInstantenous() {
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void onEffectStarted(LivingEntity entity, int amplifier) {
        super.onEffectStarted(entity, amplifier);
        entity.setAirSupply(300);
        Level level = entity.level();
        BlockPos pos = entity.blockPosition();
        SoundEvent se = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("block.bubble_column.whirlpool_inside"));
        if (se == null) return;
        if (!level.isClientSide()) {
            level.playSound(null, pos, se, SoundSource.PLAYERS, 1.0f, 1.0f);
        } else {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), se, SoundSource.PLAYERS, 1.0f, 1.0f, false);
        }
    }
}
