package dev.createdelight.oceanicdelight.registry;

import dev.createdelight.oceanicdelight.OceanicDelight;
import dev.createdelight.oceanicdelight.effect.InstantBreathEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, OceanicDelight.MODID);

    public static final DeferredHolder<MobEffect, InstantBreathEffect> INSTANT_BREATH =
            EFFECTS.register("instant_breath", InstantBreathEffect::new);

    private ModEffects() {}

    public static void register(IEventBus bus) {
        EFFECTS.register(bus);
    }
}
