package dev.createdelight.oceanicdelight.registry;

import dev.createdelight.oceanicdelight.OceanicDelight;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, OceanicDelight.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> OCEANIC_DELIGHT = TABS.register("oceanic_delight",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("item_group.oceanic_delight.oceanic_delight"))
                    .icon(() -> new ItemStack(ModBlocks.STUFFED_PUFFERFISH.get()))
                    .displayItems((parameters, out) -> {
                        out.accept(ModBlocks.SEA_PICKLE_CRATE.get().asItem());
                        out.accept(ModBlocks.SEA_GRAPE_CRATE.get().asItem());
                        out.accept(ModItems.FISHING_NET.get());
                        out.accept(ModBlocks.WILD_SEA_GRAPE.get().asItem());
                        out.accept(ModItems.SEA_GRAPE.get());
                        out.accept(ModItems.ANCIENT_FISH_EGGS.get());
                        out.accept(ModItems.SALMON_EGGS.get());
                        out.accept(ModItems.SHRIMP.get());
                        out.accept(ModItems.ELDER_GUARDIAN_EYE.get());
                        out.accept(ModItems.SEA_GRAPE_JUICE.get());
                        out.accept(ModItems.NAUTILUS_JUICE.get());
                        out.accept(ModItems.SEA_PICKLE_SLICES.get());
                        out.accept(ModItems.SHRIMP_SLICES.get());
                        out.accept(ModItems.SQUID_TENTACLES.get());
                        out.accept(ModItems.GLOW_SQUID_TENTACLES.get());
                        out.accept(ModItems.GRILLED_SQUID_TENTACLES.get());
                        out.accept(ModBlocks.SPONGE_CAKE.get().asItem());
                        out.accept(ModItems.SPONGE_CAKE_SLICE.get());
                        out.accept(ModItems.SQUID_SALAD.get());
                        out.accept(ModItems.POTATO_SALAD.get());
                        out.accept(ModItems.CAESAR_SALAD.get());
                        out.accept(ModItems.SEA_SALAD.get());
                        out.accept(ModItems.SEAFOOD_SKEWER.get());
                        out.accept(ModItems.CAVIAR_TOAST.get());
                        out.accept(ModItems.FRIED_SHRIMP.get());
                        out.accept(ModItems.SHRIMP_CHIPS.get());
                        out.accept(ModItems.TAKOYAKI.get());
                        out.accept(ModItems.STEAMED_BEEF.get());
                        out.accept(ModItems.SHRIMP_ROLL.get());
                        out.accept(ModItems.EGG_ROLL.get());
                        out.accept(ModItems.SEA_PICKLE_ROLL_SLICE.get());
                        out.accept(ModItems.SEA_PICKLE_ROLL.get());
                        out.accept(ModItems.FISH_EGG_ROLL.get());
                        out.accept(ModItems.FISH_EGG_ROLL_SLICE.get());
                        out.accept(ModItems.GLOW_SQUID_STEW.get());
                        out.accept(ModItems.GLOBULAR_RICE.get());
                        out.accept(ModItems.FISH_EGG_NOODLE_SOUP.get());
                        out.accept(ModItems.SHRIMP_STEW.get());
                        out.accept(ModItems.PASTA_WITH_EYEBALL.get());
                        out.accept(ModItems.SHRIMP_RICE.get());
                        out.accept(ModItems.SQUID_AND_PICKLES.get());
                        out.accept(ModBlocks.PAELLA_PLATE.get().asItem());
                        out.accept(ModItems.BOWL_OF_PAELLA.get());
                        out.accept(ModBlocks.STUFFED_PUFFERFISH.get().asItem());
                        out.accept(ModItems.PLATE_OF_STUFFED_PUFFERFISH.get());
                    })
                    .build());

    private ModCreativeTabs() {}

    public static void register(IEventBus bus) {
        TABS.register(bus);
    }
}
