package dev.createdelight.oceanicdelight;

import dev.createdelight.oceanicdelight.event.BrewingHandler;
import dev.createdelight.oceanicdelight.registry.ModBlocks;
import dev.createdelight.oceanicdelight.registry.ModCreativeTabs;
import dev.createdelight.oceanicdelight.registry.ModEffects;
import dev.createdelight.oceanicdelight.registry.ModItems;
import dev.createdelight.oceanicdelight.registry.ModLootModifiers;
import dev.createdelight.oceanicdelight.registry.ModPotions;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * Mod entrypoint for Oceanic Delight. All deferred registrations are wired up here;
 * per-object wiring (blocks/items/effects/etc.) lives in the {@code registry} package.
 */
@Mod(OceanicDelight.MODID)
public class OceanicDelight {
    public static final String MODID = "oceanic_delight";

    public OceanicDelight(IEventBus bus) {
        ModEffects.register(bus);
        ModBlocks.register(bus);
        ModItems.register(bus);
        ModPotions.register(bus);
        ModCreativeTabs.register(bus);
        ModLootModifiers.register(bus);
        BrewingHandler.register();
    }
}
