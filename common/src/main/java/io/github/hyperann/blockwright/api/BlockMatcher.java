package io.github.hyperann.blockwright.api;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

/** Decides whether the block at one position of a multiblock is acceptable. */
@FunctionalInterface
public interface BlockMatcher {

    boolean matches(BlockGetter level, BlockPos pos, BlockState state);

    /** Accepts anything, including air. */
    static BlockMatcher any() {
        return (level, pos, state) -> true;
    }

    static BlockMatcher air() {
        return (level, pos, state) -> state.isAir();
    }

    static BlockMatcher block(Block block) {
        return (level, pos, state) -> state.is(block);
    }

    static BlockMatcher tag(TagKey<Block> tag) {
        return (level, pos, state) -> state.is(tag);
    }

    static BlockMatcher state(Predicate<BlockState> predicate) {
        return (level, pos, state) -> predicate.test(state);
    }

    default BlockMatcher or(BlockMatcher other) {
        return (level, pos, state) -> matches(level, pos, state) || other.matches(level, pos, state);
    }
}
