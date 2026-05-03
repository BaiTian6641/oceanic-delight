package dev.createdelight.oceanicdelight.util;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * Utility bridge for applying Farmer's Delight effects (comfort / nourishment) without
 * binding us to FD's Java API at compile-time. Looks up the effect by resource location
 * so the mod still loads even if FD is missing (we are soft-tolerant here; FD is a
 * hard dependency in practice, but this keeps things robust).
 */
public final class OceanicEffects {
    public static final int SECONDS = 20;

    private OceanicEffects() {}

    public static void comfort(LivingEntity entity, int ticks) {
        apply(entity, "farmersdelight", "comfort", ticks);
    }

    public static void nourishment(LivingEntity entity, int ticks) {
        apply(entity, "farmersdelight", "nourishment", ticks);
    }

    public static void apply(LivingEntity entity, String namespace, String path, int ticks) {
        if (entity.level().isClientSide()) return;
        Holder<MobEffect> holder = BuiltInRegistries.MOB_EFFECT
                .getHolder(ResourceLocation.fromNamespaceAndPath(namespace, path))
                .orElse(null);
        if (holder == null) return;
        entity.addEffect(new MobEffectInstance(holder, ticks, 0));
    }
}
