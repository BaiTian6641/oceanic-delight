package dev.createdelight.oceanicdelight.registry;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.createdelight.oceanicdelight.OceanicDelight;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModLootModifiers {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, OceanicDelight.MODID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<OceanicDelightLootTableModifier>> OCEANIC_DELIGHT_LOOT_MODIFIER =
            SERIALIZERS.register("oceanic_delight_loot_modifier", () -> OceanicDelightLootTableModifier.CODEC);

    private ModLootModifiers() {}

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
    }

    /** Appends a secondary loot table's drops to whatever the base table produced. */
    public static final class OceanicDelightLootTableModifier extends LootModifier {
        public static final MapCodec<OceanicDelightLootTableModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
                LootModifier.codecStart(instance)
                        .and(ResourceLocation.CODEC.fieldOf("lootTable").forGetter(m -> m.lootTable))
                        .apply(instance, OceanicDelightLootTableModifier::new));

        private final ResourceLocation lootTable;

        public OceanicDelightLootTableModifier(LootItemCondition[] conditions, ResourceLocation lootTable) {
            super(conditions);
            this.lootTable = lootTable;
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
            ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, lootTable);
            context.getResolver().get(Registries.LOOT_TABLE, key)
                    .ifPresent(holder -> holder.value().getRandomItemsRaw(context, generatedLoot::add));
            return generatedLoot;
        }

        @Override
        public MapCodec<? extends IGlobalLootModifier> codec() {
            return CODEC;
        }
    }
}
