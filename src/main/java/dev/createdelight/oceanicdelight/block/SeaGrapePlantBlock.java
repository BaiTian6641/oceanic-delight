package dev.createdelight.oceanicdelight.block;

import dev.createdelight.oceanicdelight.registry.ModBlocks;
import dev.createdelight.oceanicdelight.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Sea grape vine. Grows upward in still water, with the {@code position} property
 * differentiating terminal segments (0) from mid-column segments (1); when the column
 * is three tall the top sprouts a {@link SeaGrapeFruitBlock}.
 */
public class SeaGrapePlantBlock extends Block implements SimpleWaterloggedBlock, BonemealableBlock {
    public static final IntegerProperty POSITION = IntegerProperty.create("position", 0, 1);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape SHAPE_END = box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0);
    private static final VoxelShape SHAPE_MID = box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0);

    public SeaGrapePlantBlock() {
        super(BlockBehaviour.Properties.of()
                .instrument(NoteBlockInstrument.BASEDRUM)
                .mapColor(MapColor.COLOR_BLUE)
                .sound(SoundType.WET_GRASS)
                .strength(0.0f, 1.0f)
                .noCollission()
                .noOcclusion()
                .randomTicks()
                .pushReaction(PushReaction.DESTROY)
                .isRedstoneConductor((bs, br, bp) -> false));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(WATERLOGGED, Boolean.TRUE)
                .setValue(POSITION, 0));
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
        return state.getFluidState().isEmpty();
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
        return state.getValue(POSITION) == 1 ? SHAPE_MID : SHAPE_END;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED, POSITION);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean waterlogged = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
        return this.defaultBlockState().setValue(WATERLOGGED, waterlogged);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        if (!world.getFluidState(pos).isSourceOfType(Fluids.WATER)) return false;
        BlockState below = world.getBlockState(pos.below());
        if (below.getBlock() == this) return true;
        // Otherwise require a solid-ish floor (same test as kelp).
        return Blocks.KELP_PLANT.defaultBlockState().canSurvive(world, pos) && below.getBlock() != Blocks.KELP_PLANT;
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
    public ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state) {
        return new ItemStack(ModItems.SEA_GRAPE.get());
    }

    @Override
    public @Nullable PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob) {
        return PathType.WALKABLE;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        refreshPositionState(level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, level, pos, neighborBlock, fromPos, moving);
        refreshPositionState(level, pos);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        if (random.nextFloat() >= 0.1f) return;
        tryGrow(level, pos);
    }

    private static void refreshPositionState(LevelAccessor world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof SeaGrapePlantBlock)) return;
        BlockState above = world.getBlockState(pos.above());
        int value = (above.getBlock() instanceof SeaGrapePlantBlock || above.getBlock() instanceof SeaGrapeFruitBlock) ? 1 : 0;
        if (state.getValue(POSITION) != value) {
            world.setBlock(pos, state.setValue(POSITION, value), 3);
        }
    }

    private static void tryGrow(ServerLevel level, BlockPos pos) {
        BlockPos above = pos.above();
        BlockState aboveState = level.getBlockState(above);
        if (aboveState.getBlock() instanceof SeaGrapePlantBlock || aboveState.getBlock() instanceof SeaGrapeFruitBlock) return;
        if (!level.getFluidState(above).isSourceOfType(Fluids.WATER)) return;
        if (aboveState.hasProperty(BlockStateProperties.WATERLOGGED) && aboveState.getValue(BlockStateProperties.WATERLOGGED)) return;

        boolean twoBelowArePlant = level.getBlockState(pos.below()).getBlock() instanceof SeaGrapePlantBlock
                && level.getBlockState(pos.below(2)).getBlock() instanceof SeaGrapePlantBlock;
        BlockState next = twoBelowArePlant
                ? ModBlocks.SEA_GRAPE_FRUIT.get().defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true)
                : ModBlocks.SEA_GRAPE_PLANT.get().defaultBlockState()
                        .setValue(POSITION, 0)
                        .setValue(BlockStateProperties.WATERLOGGED, true);
        level.setBlock(above, next, 3);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader world, BlockPos pos, BlockState state) {
        BlockPos above = pos.above();
        if (!world.getFluidState(above).isSourceOfType(Fluids.WATER)) return false;
        BlockState aboveState = world.getBlockState(above);
        return !aboveState.hasProperty(BlockStateProperties.WATERLOGGED) || !aboveState.getValue(BlockStateProperties.WATERLOGGED);
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        BlockState next = ModBlocks.SEA_GRAPE_PLANT.get().defaultBlockState()
                .setValue(POSITION, 0)
                .setValue(BlockStateProperties.WATERLOGGED, true);
        level.setBlock(pos.above(), next, 3);
    }
}
