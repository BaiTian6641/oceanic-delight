package dev.createdelight.oceanicdelight.block;

import dev.createdelight.oceanicdelight.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Four-bite sponge cake. Right-clicking with a Farmer's Delight knife drops a slice
 * item; right-clicking empty-handed eats a bite (consuming nothing but the bite counter
 * and granting a few food + short regeneration while underwater).
 */
public class SpongeCakeBlock extends Block {
    public static final IntegerProperty BITES = IntegerProperty.create("bites", 0, 3);
    private static final TagKey<Item> KNIVES = ItemTags.create(ResourceLocation.fromNamespaceAndPath("farmersdelight", "tools/knives"));
    private static final VoxelShape SHAPE = box(2.0, 0.0, 2.0, 14.0, 5.0, 14.0);

    public SpongeCakeBlock() {
        super(BlockBehaviour.Properties.of()
                .sound(SoundType.WOOL)
                .strength(0.5f)
                .noOcclusion()
                .isRedstoneConductor((bs, br, bp) -> false));
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
        return true;
    }

    @Override
    public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
        return 0;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BITES);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        return Blocks.CAKE.defaultBlockState().canSurvive(world, pos);
    }

    @Override
    protected BlockState updateShape(BlockState state, net.minecraft.core.Direction facing, BlockState facingState, net.minecraft.world.level.LevelAccessor world, BlockPos currentPos, BlockPos facingPos) {
        return !state.canSurvive(world, currentPos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, facing, facingState, world, currentPos, facingPos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level world, BlockPos pos, Block neighborBlock, BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, world, pos, neighborBlock, fromPos, moving);
        if (!Blocks.CAKE.defaultBlockState().canSurvive(world, pos)) {
            world.destroyBlock(pos, false);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = eatOrSlice(state, level, pos, player);
        return result == InteractionResult.PASS
                ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return eatOrSlice(state, level, pos, player);
    }

    private InteractionResult eatOrSlice(BlockState state, Level level, BlockPos pos, Player player) {
        ItemStack mainHand = player.getMainHandItem();
        if (mainHand.is(KNIVES)) {
            player.swing(InteractionHand.MAIN_HAND, true);
            if (!level.isClientSide()) {
                playSound(level, pos, "block.wool.break");
                if (level instanceof ServerLevel sl) {
                    ItemEntity ie = new ItemEntity(sl, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5,
                            new ItemStack(ModItems.SPONGE_CAKE_SLICE.get()));
                    ie.setPickUpDelay(5);
                    sl.addFreshEntity(ie);
                }
                advanceOrDestroy(level, pos, state);
            }
            return InteractionResult.SUCCESS;
        }

        FoodData food = player.getFoodData();
        if (food.getFoodLevel() >= 20 && !player.getAbilities().instabuild) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            playSound(level, pos, "entity.generic.eat");
            advanceOrDestroy(level, pos, state);
            food.setFoodLevel(food.getFoodLevel() + 3);
            food.setSaturation(food.getSaturationLevel() + 1.0f);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 600, 0));
        }
        player.swing(InteractionHand.MAIN_HAND, true);
        return InteractionResult.CONSUME;
    }

    private static void advanceOrDestroy(Level level, BlockPos pos, BlockState state) {
        int bites = state.getValue(BITES);
        if (bites < 3) {
            level.setBlock(pos, state.setValue(BITES, bites + 1), 3);
        } else {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
    }

    private static void playSound(Level level, BlockPos pos, String id) {
        SoundEvent se = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse(id));
        if (se == null) return;
        level.playSound(null, pos, se, SoundSource.PLAYERS, 1.0f, 1.0f);
    }
}
