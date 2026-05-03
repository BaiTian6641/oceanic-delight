package dev.createdelight.oceanicdelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Common base for "plate of food" blocks (paella, stuffed pufferfish). Handles horizontal
 * facing, waterlogging, the {@code servings} property and the right-click-with-bowl
 * serving loop. Subclasses only need to provide the voxel shape, map colour/sound and
 * the served item.
 */
public abstract class ServingBlock extends Block implements SimpleWaterloggedBlock {
    public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 0, 4);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    protected ServingBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(WATERLOGGED, Boolean.FALSE)
                .setValue(SERVINGS, 4));
    }

    /** Item returned into the player's inventory when they serve themselves with a bowl. */
    protected abstract ItemStack servedItem();

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
        return state.getFluidState().isEmpty();
    }

    @Override
    public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
        return 0;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED, SERVINGS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean waterlogged = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(WATERLOGGED, waterlogged);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        return Blocks.CAKE.defaultBlockState().canSurvive(world, pos);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor world, BlockPos currentPos, BlockPos facingPos) {
        if (state.getValue(WATERLOGGED)) {
            world.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        }
        return !state.canSurvive(world, currentPos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, facing, facingState, world, currentPos, facingPos);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = consumeServing(state, level, pos, player);
        return result == InteractionResult.PASS
                ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return consumeServing(state, level, pos, player);
    }

    private InteractionResult consumeServing(BlockState state, Level level, BlockPos pos, Player player) {
        int servings = state.getValue(SERVINGS);
        if (servings <= 0) {
            player.swing(InteractionHand.MAIN_HAND, true);
            Block.dropResources(state, level, pos, null);
            level.destroyBlock(pos, false);
            return InteractionResult.PASS;
        }

        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        boolean hasBowl = main.is(Items.BOWL) || off.is(Items.BOWL);
        if (!hasBowl) {
            if (!level.isClientSide()) {
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable("block.oceanic_delight.needs_bowl"), true);
            }
            return InteractionResult.PASS;
        }

        playEquipSound(level, pos);
        player.swing(InteractionHand.MAIN_HAND, true);

        if (!player.getAbilities().instabuild) {
            if (main.is(Items.BOWL)) main.shrink(1); else off.shrink(1);
        }
        ItemStack served = servedItem();
        if (!player.getInventory().add(served)) player.drop(served, false);

        level.setBlock(pos, state.setValue(SERVINGS, servings - 1), 3);
        if (servings - 1 == 0) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
        return InteractionResult.SUCCESS;
    }

    private static void playEquipSound(Level level, BlockPos pos) {
        net.minecraft.sounds.SoundEvent se = net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT
                .get(net.minecraft.resources.ResourceLocation.withDefaultNamespace("item.armor.equip_generic"));
        if (se == null) return;
        if (!level.isClientSide()) {
            level.playSound(null, pos, se, net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.0f);
        } else {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), se, net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.0f, false);
        }
    }

    /** Helper exposing the serving-decrement for subclasses that want custom consume logic. */
    protected final InteractionResult defaultServe(BlockState state, Level level, BlockPos pos, Player player) {
        return consumeServing(state, level, pos, player);
    }
}
