package dev.createdelight.oceanicdelight.registry;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;

/**
 * Centralised food definitions. Grouping them here (a la
 * {@code vectorwing.farmersdelight.common.FoodValues}) keeps item registration succinct.
 */
public final class ModFoods {
    private ModFoods() {}

    private static FoodProperties simple(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
    }

    public static final FoodProperties SALMON_EGGS = simple(3, 0.8f);
    public static final FoodProperties CAVIAR_TOAST = simple(4, 0.9f);
    public static final FoodProperties FISH_EGG_ROLL = simple(11, 0.9f);
    public static final FoodProperties FISH_EGG_ROLL_SLICE = simple(5, 0.8f);
    public static final FoodProperties SEA_PICKLE_SLICES = simple(3, 0.2f);
    public static final FoodProperties FISH_EGG_NOODLE_SOUP = simple(12, 0.9f);
    public static final FoodProperties GLOBULAR_RICE = simple(15, 0.9f);
    public static final FoodProperties PASTA_WITH_EYEBALL = simple(15, 1.1f);
    public static final FoodProperties STEAMED_BEEF = simple(7, 0.5f);
    public static final FoodProperties EGG_ROLL = simple(8, 0.5f);
    public static final FoodProperties POTATO_SALAD = simple(8, 0.6f);
    public static final FoodProperties CAESAR_SALAD = simple(9, 0.8f);
    public static final FoodProperties SEA_SALAD = simple(7, 0.2f);
    public static final FoodProperties SQUID_TENTACLES = simple(3, 0.5f);
    public static final FoodProperties GLOW_SQUID_TENTACLES = simple(3, 0.5f);
    public static final FoodProperties GRILLED_SQUID_TENTACLES = simple(7, 0.7f);
    public static final FoodProperties SQUID_AND_PICKLES = simple(11, 0.7f);
    public static final FoodProperties TAKOYAKI = simple(9, 0.5f);
    public static final FoodProperties GLOW_SQUID_STEW = simple(9, 0.7f);
    public static final FoodProperties SHRIMP_SLICES = simple(4, 0.5f);
    public static final FoodProperties FRIED_SHRIMP = simple(7, 0.7f);
    public static final FoodProperties SEAFOOD_SKEWER = simple(11, 0.7f);
    public static final FoodProperties SHRIMP_RICE = simple(14, 0.75f);
    public static final FoodProperties SHRIMP_CHIPS = simple(4, 0.3f);
    public static final FoodProperties SHRIMP_ROLL = simple(11, 0.8f);
    public static final FoodProperties SHRIMP_STEW = simple(15, 0.9f);
    public static final FoodProperties SQUID_SALAD = simple(7, 0.9f);
    public static final FoodProperties SEA_PICKLE_ROLL = simple(13, 0.5f);
    public static final FoodProperties SEA_PICKLE_ROLL_SLICE = simple(7, 0.4f);
    public static final FoodProperties PLATE_OF_PAELLA = simple(14, 0.75f);

    public static final FoodProperties SHRIMP = new FoodProperties.Builder()
            .nutrition(4).saturationModifier(0.1f)
            .effect(new MobEffectInstance(MobEffects.HUNGER, 300, 0), 0.9f)
            .build();

    public static final FoodProperties ELDER_GUARDIAN_EYE = new FoodProperties.Builder()
            .nutrition(10).saturationModifier(0.3f)
            .build();

    public static final FoodProperties ANCIENT_FISH_EGGS = new FoodProperties.Builder()
            .nutrition(7).saturationModifier(3.0f).alwaysEdible()
            .effect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 900, 0), 1.0f)
            .build();

    public static final FoodProperties NAUTILUS_JUICE = new FoodProperties.Builder()
            .nutrition(0).saturationModifier(0.0f).alwaysEdible()
            .effect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 0), 1.0f)
            .build();

    public static final FoodProperties SEA_GRAPE = new FoodProperties.Builder()
            .nutrition(2).saturationModifier(0.6f).alwaysEdible()
            .build();

    public static final FoodProperties SEA_GRAPE_JUICE = new FoodProperties.Builder()
            .nutrition(0).saturationModifier(0.0f).alwaysEdible()
            .effect(new MobEffectInstance(MobEffects.WATER_BREATHING, 1200, 0), 1.0f)
            .build();

    public static final FoodProperties SPONGE_CAKE_SLICE = new FoodProperties.Builder()
            .nutrition(3).saturationModifier(0.1f)
            .effect(new MobEffectInstance(MobEffects.WATER_BREATHING, 600, 0), 1.0f)
            .build();

    public static final FoodProperties PLATE_OF_STUFFED_PUFFERFISH = new FoodProperties.Builder()
            .nutrition(14).saturationModifier(0.75f)
            .effect(new MobEffectInstance(MobEffects.HUNGER, 200, 0), 0.3f)
            .build();
}
