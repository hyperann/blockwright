package io.github.hyperann.blockwright.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;

import java.util.List;

/**
 * A structure found in the world.
 *
 * @param pattern       the pattern that matched
 * @param controllerPos world position of the controller block
 * @param rotation      how the pattern was turned around the controller to fit
 * @param positions     world positions of every block that is part of the structure
 */
public record MultiblockMatch(MultiblockPattern pattern, BlockPos controllerPos, Rotation rotation,
                              List<BlockPos> positions) {
}
