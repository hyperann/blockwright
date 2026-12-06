package io.github.hyperann.blockwright.api;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

import java.util.HashMap;
import java.util.Map;

/** A world made of a map: every position is air until a test puts a block there. */
public final class FakeLevel implements BlockGetter {

    private final Map<BlockPos, BlockState> blocks = new HashMap<>();

    /** Loads Minecraft's block registry. Must run before a test touches {@link Blocks}. */
    public static void bootstrapMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    public FakeLevel set(BlockPos pos, Block block) {
        return set(pos, block.defaultBlockState());
    }

    public FakeLevel set(BlockPos pos, BlockState state) {
        blocks.put(pos.immutable(), state);
        return this;
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return blocks.getOrDefault(pos, Blocks.AIR.defaultBlockState());
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return getBlockState(pos).getFluidState();
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos pos) {
        return null;
    }

    @Override
    public int getHeight() {
        return 384;
    }

    @Override
    public int getMinY() {
        return -64;
    }
}
