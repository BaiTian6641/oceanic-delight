package dev.createdelight.oceanicdelight.event;

import dev.createdelight.oceanicdelight.registry.ModItems;
import dev.createdelight.oceanicdelight.registry.ModPotions;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;

/** Registers the three Oceanic Delight potion brewing recipes on the NeoForge event bus. */
public final class BrewingHandler {
    private BrewingHandler() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(BrewingHandler::onRegisterBrewing);
    }

    private static void onRegisterBrewing(RegisterBrewingRecipesEvent event) {
        event.getBuilder().addMix(Potions.AWKWARD, ModItems.ELDER_GUARDIAN_EYE.get(), ModPotions.MINING_FATIGUE);
        event.getBuilder().addMix(ModPotions.MINING_FATIGUE, Items.REDSTONE, ModPotions.MINING_FATIGUE_EXTENDED);
        event.getBuilder().addMix(ModPotions.MINING_FATIGUE, Items.GLOWSTONE_DUST, ModPotions.MINING_FATIGUE_TWO);
    }
}