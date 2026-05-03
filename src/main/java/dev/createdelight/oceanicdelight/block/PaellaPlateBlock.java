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

/** Flat plate of paella that serves up to four bowls when right-clicked with a bowl. */
public class PaellaPlateBlock extends ServingBlock {
    private static final VoxelShape SHAPE = box(1.0, 0.0, 1.0, 15.0, 4.0, 15.0);

    public PaellaPlateBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_RED)
                .sound(SoundType.STONE)
                .strength(1.25f, 11.0f)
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
        return SHAPE;
    }

    @Override
    protected ItemStack servedItem() {
        return new ItemStack(ModItems.BOWL_OF_PAELLA.get());
    }
}
