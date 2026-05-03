package dev.createdelight.oceanicdelight.item;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/**
 * Net tool used to harvest kelp / tall seagrass. Rolls the
 * {@code gameplay/fishing_net_on_*} loot tables and may spawn a squid when harvesting
 * kelp. Formerly split across an MCreator item class and a procedure; now one piece.
 */
public class FishingNetItem extends Item {
    private static final ResourceLocation DAMAGE_ID = ResourceLocation.fromNamespaceAndPath("oceanic_delight", "fishing_net_damage");
    private static final ResourceLocation SPEED_ID = ResourceLocation.fromNamespaceAndPath("oceanic_delight", "fishing_net_speed");

    public FishingNetItem() {
        super(new Properties()
                .stacksTo(1)
                .durability(92)
                .rarity(Rarity.COMMON)
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE,
                                new AttributeModifier(DAMAGE_ID, 5.0, AttributeModifier.Operation.ADD_VALUE),
                                EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_SPEED,
                                new AttributeModifier(SPEED_ID, -2.8, AttributeModifier.Operation.ADD_VALUE),
                                EquipmentSlotGroup.MAINHAND)
                        .build()));
    }

    @Override
    public int getEnchantmentValue() {
        return 4;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        InteractionResult parent = super.useOn(context);
        Player player = context.getPlayer();
        if (player == null) return parent;

        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        ItemStack stack = context.getItemInHand();

        player.getCooldowns().addCooldown(this, 10);
        playSound(level, pos, "item.armor.equip_leather", 1.0f, 1.1f);

        var block = level.getBlockState(pos).getBlock();
        if (block == Blocks.KELP) {
            var above = level.getBlockState(pos.above()).getBlock();
            if (above == Blocks.KELP || above == Blocks.KELP_PLANT) {
                player.getCooldowns().addCooldown(this, 50);
                damageNet(player, stack);
                rollLoot(level, pos, "gameplay/fishing_net_on_kelp");
                if (!level.isClientSide() && level.random.nextFloat() < 0.2f) {
                    level.destroyBlock(pos, false);
                }
                if (level instanceof ServerLevel sl && sl.random.nextFloat() < 0.2f) {
                    var squid = EntityType.SQUID.spawn(sl, pos, MobSpawnType.MOB_SUMMONED);
                    if (squid != null) squid.setDeltaMovement(Vec3.ZERO);
                }
            }
        } else if (block == Blocks.TALL_SEAGRASS) {
            player.getCooldowns().addCooldown(this, 50);
            damageNet(player, stack);
            rollLoot(level, pos, "gameplay/fishing_net_on_sea_grass");
            if (!level.isClientSide() && level.random.nextFloat() < 0.05f) {
                level.destroyBlock(pos, false);
            }
        }
        return parent;
    }

    private static void damageNet(Player player, ItemStack stack) {
        if (player instanceof ServerPlayer sp && sp.gameMode.getGameModeForPlayer() == GameType.CREATIVE) return;
        if (player instanceof LivingEntity le) {
            stack.hurtAndBreak(1, le, EquipmentSlot.MAINHAND);
        }
    }

    private static void rollLoot(Level level, BlockPos pos, String lootPath) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE,
                ResourceLocation.fromNamespaceAndPath("oceanic_delight", lootPath));
        Optional<Holder.Reference<LootTable>> holder = serverLevel.getServer().reloadableRegistries().lookup()
                .lookup(Registries.LOOT_TABLE).flatMap(r -> r.get(key));
        holder.ifPresent(h -> {
            LootParams params = new LootParams.Builder(serverLevel)
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                    .withParameter(LootContextParams.BLOCK_STATE, serverLevel.getBlockState(pos))
                    .withOptionalParameter(LootContextParams.BLOCK_ENTITY, serverLevel.getBlockEntity(pos))
                    .create(LootContextParamSets.BLOCK);
            for (ItemStack drop : h.value().getRandomItems(params)) {
                ItemEntity ie = new ItemEntity(serverLevel, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, drop);
                ie.setPickUpDelay(10);
                serverLevel.addFreshEntity(ie);
            }
        });
    }

    private static void playSound(Level level, BlockPos pos, String id, float volume, float pitch) {
        SoundEvent se = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse(id));
        if (se == null) return;
        if (!level.isClientSide()) {
            level.playSound(null, pos, se, SoundSource.PLAYERS, volume, pitch);
        } else {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), se, SoundSource.PLAYERS, volume, pitch, false);
        }
    }
}
