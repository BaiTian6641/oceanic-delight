package dev.createdelight.oceanicdelight.registry;

import static dev.createdelight.oceanicdelight.util.OceanicEffects.SECONDS;

import dev.createdelight.oceanicdelight.OceanicDelight;
import dev.createdelight.oceanicdelight.item.BottleDrinkItem;
import dev.createdelight.oceanicdelight.item.BowlFoodItem;
import dev.createdelight.oceanicdelight.item.FishingNetItem;
import dev.createdelight.oceanicdelight.item.SeaGrapeItem;
import dev.createdelight.oceanicdelight.util.OceanicEffects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Central item registry. Food/effect logic previously split across one class per item
 * is now inlined here using {@link BowlFoodItem} / {@link BottleDrinkItem} lambdas and
 * {@link OceanicEffects}.
 */
public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(OceanicDelight.MODID);

    // -- Ingredients --------------------------------------------------------
    public static final DeferredItem<Item> SALMON_EGGS = plainFood("salmon_eggs", ModFoods.SALMON_EGGS, 64);
    public static final DeferredItem<Item> CAVIAR_TOAST = plainFood("caviar_toast", ModFoods.CAVIAR_TOAST, 64);
    public static final DeferredItem<Item> ELDER_GUARDIAN_EYE = ITEMS.register("elder_guardian_eye",
            () -> new Item(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON).food(ModFoods.ELDER_GUARDIAN_EYE)));
    public static final DeferredItem<Item> SHRIMP = plainFood("shrimp", ModFoods.SHRIMP, 64);
    public static final DeferredItem<Item> SHRIMP_SLICES = plainFood("shrimp_slices", ModFoods.SHRIMP_SLICES, 64);
    public static final DeferredItem<Item> SEA_PICKLE_SLICES = plainFood("sea_pickle_slices", ModFoods.SEA_PICKLE_SLICES, 64);
    public static final DeferredItem<Item> SQUID_TENTACLES = plainFood("squid_tentacles", ModFoods.SQUID_TENTACLES, 64);
    public static final DeferredItem<Item> GLOW_SQUID_TENTACLES = plainFood("glow_squid_tentacles", ModFoods.GLOW_SQUID_TENTACLES, 64);
    public static final DeferredItem<Item> GRILLED_SQUID_TENTACLES = plainFood("grilled_squid_tentacles", ModFoods.GRILLED_SQUID_TENTACLES, 64);

    public static final DeferredItem<Item> ANCIENT_FISH_EGGS = ITEMS.register("ancient_fish_eggs",
            () -> new TooltippedItem(new Item.Properties().stacksTo(64).rarity(Rarity.RARE).food(ModFoods.ANCIENT_FISH_EGGS),
                    "item.oceanic_delight.ancient_fish_eggs.tooltip", ChatFormatting.AQUA));

    // -- Snacks / skewers (plain Items) ------------------------------------
    public static final DeferredItem<Item> FISH_EGG_ROLL = plainFood("fish_egg_roll", ModFoods.FISH_EGG_ROLL, 64);
    public static final DeferredItem<Item> FISH_EGG_ROLL_SLICE = plainFood("fish_egg_roll_slice", ModFoods.FISH_EGG_ROLL_SLICE, 64);
    public static final DeferredItem<Item> STEAMED_BEEF = plainFood("steamed_beef", ModFoods.STEAMED_BEEF, 64);
    public static final DeferredItem<Item> EGG_ROLL = plainFood("egg_roll", ModFoods.EGG_ROLL, 64);
    public static final DeferredItem<Item> TAKOYAKI = plainFood("takoyaki", ModFoods.TAKOYAKI, 64);
    public static final DeferredItem<Item> FRIED_SHRIMP = plainFood("fried_shrimp", ModFoods.FRIED_SHRIMP, 64);
    public static final DeferredItem<Item> SEAFOOD_SKEWER = plainFood("seafood_skewer", ModFoods.SEAFOOD_SKEWER, 64);
    public static final DeferredItem<Item> SHRIMP_CHIPS = plainFood("shrimp_chips", ModFoods.SHRIMP_CHIPS, 64);
    public static final DeferredItem<Item> SHRIMP_ROLL = plainFood("shrimp_roll", ModFoods.SHRIMP_ROLL, 64);
    public static final DeferredItem<Item> SEA_PICKLE_ROLL = plainFood("sea_pickle_roll", ModFoods.SEA_PICKLE_ROLL, 64);
    public static final DeferredItem<Item> SEA_PICKLE_ROLL_SLICE = plainFood("sea_pickle_roll_slice", ModFoods.SEA_PICKLE_ROLL_SLICE, 64);
    public static final DeferredItem<Item> SPONGE_CAKE_SLICE = plainFood("sponge_cake_slice", ModFoods.SPONGE_CAKE_SLICE, 64);

    // -- Bowl foods (leave an empty bowl) ----------------------------------
    public static final DeferredItem<Item> FISH_EGG_NOODLE_SOUP = bowlFood("fish_egg_noodle_soup", ModFoods.FISH_EGG_NOODLE_SOUP, null);
    public static final DeferredItem<Item> GLOBULAR_RICE = bowlFood("globular_rice", ModFoods.GLOBULAR_RICE, null, Rarity.UNCOMMON);
    public static final DeferredItem<Item> PASTA_WITH_EYEBALL = bowlFood("pasta_with_eyeball", ModFoods.PASTA_WITH_EYEBALL,
            e -> OceanicEffects.nourishment(e, 5 * 60 * SECONDS), Rarity.UNCOMMON);
    public static final DeferredItem<Item> POTATO_SALAD = bowlFood("potato_salad", ModFoods.POTATO_SALAD, null);
    public static final DeferredItem<Item> CAESAR_SALAD = bowlFood("caesar_salad", ModFoods.CAESAR_SALAD, null);
    public static final DeferredItem<Item> SEA_SALAD = bowlFood("sea_salad", ModFoods.SEA_SALAD, null);
    public static final DeferredItem<Item> SQUID_AND_PICKLES = bowlFood("squid_and_pickles", ModFoods.SQUID_AND_PICKLES,
            e -> OceanicEffects.nourishment(e, 3 * 60 * SECONDS));
    public static final DeferredItem<Item> GLOW_SQUID_STEW = bowlFood("glow_squid_stew", ModFoods.GLOW_SQUID_STEW,
            e -> OceanicEffects.comfort(e, 3 * 60 * SECONDS));
    public static final DeferredItem<Item> SHRIMP_RICE = bowlFood("shrimp_rice", ModFoods.SHRIMP_RICE,
            e -> OceanicEffects.nourishment(e, 3 * 60 * SECONDS));
    public static final DeferredItem<Item> SHRIMP_STEW = bowlFood("shrimp_stew", ModFoods.SHRIMP_STEW,
            e -> OceanicEffects.comfort(e, 5 * 60 * SECONDS));
    public static final DeferredItem<Item> SQUID_SALAD = bowlFood("squid_salad", ModFoods.SQUID_SALAD,
            e -> e.addEffect(new MobEffectInstance(ModEffects.INSTANT_BREATH, 1, 0)));
    public static final DeferredItem<Item> BOWL_OF_PAELLA = bowlFood("bowl_of_paella", ModFoods.PLATE_OF_PAELLA,
            e -> OceanicEffects.nourishment(e, 5 * 60 * SECONDS));
    public static final DeferredItem<Item> PLATE_OF_STUFFED_PUFFERFISH = bowlFood("plate_of_stuffed_pufferfish",
            ModFoods.PLATE_OF_STUFFED_PUFFERFISH, e -> OceanicEffects.nourishment(e, 5 * 60 * SECONDS));

    // -- Drinks (leave a glass bottle) -------------------------------------
    public static final DeferredItem<Item> NAUTILUS_JUICE = ITEMS.register("nautilus_juice",
            () -> new BottleDrinkItem(new Item.Properties().stacksTo(16).food(ModFoods.NAUTILUS_JUICE),
                    e -> {}, "item.oceanic_delight.nautilus_juice.tooltip", ChatFormatting.BLUE));
    public static final DeferredItem<Item> SEA_GRAPE_JUICE = ITEMS.register("sea_grape_juice",
            () -> new BottleDrinkItem(new Item.Properties().stacksTo(16).food(ModFoods.SEA_GRAPE_JUICE),
                    e -> e.addEffect(new MobEffectInstance(ModEffects.INSTANT_BREATH, 1, 0)),
                    "item.oceanic_delight.sea_grape_juice.tooltip", ChatFormatting.AQUA));

    // -- Sea grape fruit & special tools -----------------------------------
    public static final DeferredItem<Item> SEA_GRAPE = ITEMS.register("sea_grape", SeaGrapeItem::new);
    public static final DeferredItem<Item> FISHING_NET = ITEMS.register("fishing_net", FishingNetItem::new);

    // -- Block items --------------------------------------------------------
    public static final DeferredItem<Item> SEA_PICKLE_CRATE = blockItem(ModBlocks.SEA_PICKLE_CRATE);
    public static final DeferredItem<Item> SEA_GRAPE_CRATE = blockItem(ModBlocks.SEA_GRAPE_CRATE);
    public static final DeferredItem<Item> SPONGE_CAKE = blockItem(ModBlocks.SPONGE_CAKE);
    public static final DeferredItem<Item> PAELLA_PLATE = blockItem(ModBlocks.PAELLA_PLATE);
    public static final DeferredItem<Item> STUFFED_PUFFERFISH = blockItem(ModBlocks.STUFFED_PUFFERFISH);
    public static final DeferredItem<Item> SEA_GRAPE_PLANT = blockItem(ModBlocks.SEA_GRAPE_PLANT);
    public static final DeferredItem<Item> SEA_GRAPE_FRUIT = blockItem(ModBlocks.SEA_GRAPE_FRUIT);
    public static final DeferredItem<Item> WILD_SEA_GRAPE = blockItem(ModBlocks.WILD_SEA_GRAPE);

    private ModItems() {}

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

    // ---------------------------------------------------------------- helpers
    private static DeferredItem<Item> plainFood(String id, FoodProperties food, int stack) {
        return ITEMS.register(id, () -> new Item(new Item.Properties().stacksTo(stack).food(food)));
    }

    private static DeferredItem<Item> bowlFood(String id, FoodProperties food, Consumer<LivingEntity> onConsume) {
        return bowlFood(id, food, onConsume, null);
    }

    private static DeferredItem<Item> bowlFood(String id, FoodProperties food, Consumer<LivingEntity> onConsume, Rarity rarity) {
        return ITEMS.register(id, () -> {
            Item.Properties props = new Item.Properties().stacksTo(16).food(food);
            if (rarity != null) props = props.rarity(rarity);
            return onConsume == null ? new BowlFoodItem(props) : new BowlFoodItem(props, onConsume);
        });
    }

    private static DeferredItem<Item> blockItem(DeferredBlock<? extends Block> block) {
        Supplier<? extends Block> sup = block;
        return ITEMS.register(block.getId().getPath(), () -> new BlockItem(sup.get(), new Item.Properties()));
    }

    /** Plain-Item variant that shows a single translatable tooltip line. */
    private static final class TooltippedItem extends Item {
        private final String key;
        private final ChatFormatting colour;

        private TooltippedItem(Properties props, String key, ChatFormatting colour) {
            super(props);
            this.key = key;
            this.colour = colour;
        }

        @Override
        public void appendHoverText(net.minecraft.world.item.ItemStack stack, TooltipContext context,
                                    java.util.List<net.minecraft.network.chat.Component> tooltip,
                                    net.minecraft.world.item.TooltipFlag flag) {
            super.appendHoverText(stack, context, tooltip, flag);
            net.minecraft.network.chat.Component line = net.minecraft.network.chat.Component.translatable(key);
            tooltip.add(colour != null ? line.copy().withStyle(colour) : line);
        }
    }
}
