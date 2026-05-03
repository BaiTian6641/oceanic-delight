package dev.createdelight.oceanicdelight.block;

import dev.createdelight.oceanicdelight.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Pufferfish that shrinks as it is served. Uses the shared {@link ServingBlock} consume
 * logic, overriding only the voxel shape so each remaining serving changes visually.
 */
public class StuffedPufferfishBlock extends ServingBlock {
    public StuffedPufferfishBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_YELLOW)
                .sound(SoundType.WOOL)
                .strength(0.5f, 6.0f)
                .noOcclusion()
                .pushReaction(PushReaction.DESTROY)
                .isRedstoneConductor((bs, br, bp) -> false));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        double top = switch (state.getValue(SERVINGS)) {
            case 1 -> 4.0;
            case 2 -> 6.0;
            case 3 -> 8.0;
            case 4 -> 10.0;
            default -> 4.0;
        };
        return box(3.0, 0.0, 3.0, 13.0, top, 13.0);
    }

    @Override
    protected ItemStack servedItem() {
        return new ItemStack(ModItems.PLATE_OF_STUFFED_PUFFERFISH.get());
    }
}
