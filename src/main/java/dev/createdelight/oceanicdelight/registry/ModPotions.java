package dev.createdelight.oceanicdelight.registry;

import dev.createdelight.oceanicdelight.OceanicDelight;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModPotions {
    public static final DeferredRegister<Potion> POTIONS =
            DeferredRegister.create(BuiltInRegistries.POTION, OceanicDelight.MODID);

    public static final DeferredHolder<Potion, Potion> MINING_FATIGUE = POTIONS.register("mining_fatigue",
            () -> new Potion(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 2400, 0, false, true)));
    public static final DeferredHolder<Potion, Potion> MINING_FATIGUE_EXTENDED = POTIONS.register("mining_fatigue_extended",
            () -> new Potion(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 7200, 0, false, true)));
    public static final DeferredHolder<Potion, Potion> MINING_FATIGUE_TWO = POTIONS.register("mining_fatigue_two",
            () -> new Potion(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 1200, 1, false, true)));

    private ModPotions() {}

    public static void register(IEventBus bus) {
        POTIONS.register(bus);
    }
}
