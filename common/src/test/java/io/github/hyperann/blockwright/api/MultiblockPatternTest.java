package io.github.hyperann.blockwright.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MultiblockPatternTest {

    private static MultiblockPattern.Builder lShape() {
        // Controller at the west end of a row of three, one extra block above the east end.
        return MultiblockPattern.builder()
                .layer("CBB")
                .layer("  B")
                .where('B', BlockMatcher.any())
                .controller('C', BlockMatcher.any());
    }

    @Test
    void offsetsAreRelativeToController() {
        List<BlockPos> offsets = lShape().build().offsets(Rotation.NONE);
        assertEquals(Set.of(new BlockPos(0, 0, 0), new BlockPos(1, 0, 0), new BlockPos(2, 0, 0), new BlockPos(2, 1, 0)),
                Set.copyOf(offsets));
    }

    @Test
    void ignoredCellsProduceNoEntries() {
        assertEquals(4, lShape().build().entries().size());
    }

    @Test
    void rotationTurnsAroundController() {
        MultiblockPattern pattern = lShape().build();
        // Half a turn sends east (+x) to west (-x); height is unchanged.
        assertEquals(Set.of(new BlockPos(0, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(-2, 0, 0), new BlockPos(-2, 1, 0)),
                Set.copyOf(pattern.offsets(Rotation.CLOCKWISE_180)));
        // A quarter turn clockwise sends east (+x) to south (+z).
        assertEquals(Set.of(new BlockPos(0, 0, 0), new BlockPos(0, 0, 1), new BlockPos(0, 0, 2), new BlockPos(0, 1, 2)),
                Set.copyOf(pattern.offsets(Rotation.CLOCKWISE_90)));
    }

    @Test
    void rejectsBadDefinitions() {
        assertThrows(IllegalStateException.class, () -> MultiblockPattern.builder()
                .layer("BB").where('B', BlockMatcher.any()).build(), "no controller");
        assertThrows(IllegalStateException.class, () -> MultiblockPattern.builder()
                .layer("CC").controller('C', BlockMatcher.any()).build(), "two controllers");
        assertThrows(IllegalStateException.class, () -> MultiblockPattern.builder()
                .layer("CX").controller('C', BlockMatcher.any()).build(), "undefined symbol");
        assertThrows(IllegalArgumentException.class, () -> MultiblockPattern.builder()
                .layer("CB").layer("B"), "layer size mismatch");
    }
}
