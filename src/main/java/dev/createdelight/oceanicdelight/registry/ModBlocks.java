package dev.createdelight.oceanicdelight.registry;

import dev.createdelight.oceanicdelight.OceanicDelight;
import dev.createdelight.oceanicdelight.block.CrateBlock;
import dev.createdelight.oceanicdelight.block.PaellaPlateBlock;
import dev.createdelight.oceanicdelight.block.SeaGrapeFruitBlock;
import dev.createdelight.oceanicdelight.block.SeaGrapePlantBlock;
import dev.createdelight.oceanicdelight.block.SpongeCakeBlock;
import dev.createdelight.oceanicdelight.block.StuffedPufferfishBlock;
import dev.createdelight.oceanicdelight.block.WildSeaGrapeBlock;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(OceanicDelight.MODID);

    public static final DeferredBlock<Block> SEA_PICKLE_CRATE = BLOCKS.register("sea_pickle_crate", CrateBlock::new);
    public static final DeferredBlock<Block> SEA_GRAPE_CRATE = BLOCKS.register("sea_grape_crate", CrateBlock::new);
    public static final DeferredBlock<Block> SPONGE_CAKE = BLOCKS.register("sponge_cake", SpongeCakeBlock::new);
    public static final DeferredBlock<Block> PAELLA_PLATE = BLOCKS.register("paella_plate", PaellaPlateBlock::new);
    public static final DeferredBlock<Block> STUFFED_PUFFERFISH = BLOCKS.register("stuffed_pufferfish", StuffedPufferfishBlock::new);
    public static final DeferredBlock<Block> SEA_GRAPE_PLANT = BLOCKS.register("sea_grape_plant", SeaGrapePlantBlock::new);
    public static final DeferredBlock<Block> SEA_GRAPE_FRUIT = BLOCKS.register("sea_grape_fruit", SeaGrapeFruitBlock::new);
    public static final DeferredBlock<Block> WILD_SEA_GRAPE = BLOCKS.register("wild_sea_grape", WildSeaGrapeBlock::new);

    private ModBlocks() {}

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
