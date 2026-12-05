package com.linyu.greeter;

import net.minecraft.block.Block;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class StardustBushBlock extends Block {
    public static final BooleanProperty LIT = BooleanProperty.of("lit");

    private static final VoxelShape SHAPE = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 13.0, 14.0);

    public StardustBushBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected boolean isTransparent(BlockState state) {
        return true;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        BlockPos below = pos.down();
        return world.getBlockState(below).isSolidBlock(world, below);
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        boolean night = world.isNight();
        if (night) {
            if (random.nextInt(2) == 0) {
                world.setBlockState(pos, state.with(LIT, !state.get(LIT)), 3);
            }
        } else if (state.get(LIT)) {
            world.setBlockState(pos, state.with(LIT, false), 3);
        }
    }

    @Override
    protected void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
        super.onBlockAdded(state, world, pos, oldState, notify);
        if (!world.isClient()) {
            world.scheduleBlockTick(pos, this, 6);
        }
    }

    @Override
    protected void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        world.scheduleBlockTick(pos, this, 30 + random.nextInt(30));
        boolean night = world.isNight();
        if (night) {
            if (random.nextInt(2) == 0) {
                world.setBlockState(pos, state.with(LIT, !state.get(LIT)), 3);
            }
        } else if (state.get(LIT)) {
            world.setBlockState(pos, state.with(LIT, false), 3);
        }
        if (random.nextInt(2) == 0) {
            world.spawnParticles(ModParticles.STARLIGHT,
                    pos.getX() + 0.2 + random.nextDouble() * 0.6,
                    pos.getY() + 0.35 + random.nextDouble() * 0.8,
                    pos.getZ() + 0.2 + random.nextDouble() * 0.6,
                    1, 0.0, 0.01, 0.0, 0.0);
        }
    }
}
