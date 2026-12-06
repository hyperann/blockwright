package io.github.hyperann.blockwright.debug;

import io.github.hyperann.blockwright.api.FakeLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DebugCommandTest {

    private static final BlockPos FURNACE = new BlockPos(3, 70, 5);

    @BeforeAll
    static void bootstrap() {
        FakeLevel.bootstrapMinecraft();
    }

    @Test
    void reportsMatchAndRotation() {
        // Bricks run south of the furnace: a quarter turn clockwise from the pattern's east.
        FakeLevel level = new FakeLevel()
                .set(FURNACE, Blocks.FURNACE)
                .set(FURNACE.south(1), Blocks.BRICKS)
                .set(FURNACE.south(2), Blocks.BRICKS)
                .set(FURNACE.south(2).above(), Blocks.GLASS);
        assertEquals("Matched at 3, 70, 5: rotation CLOCKWISE_90, 4 blocks", DebugCommand.describe(level, FURNACE));
    }

    @Test
    void reportsNoMatch() {
        FakeLevel level = new FakeLevel().set(FURNACE, Blocks.FURNACE).set(FURNACE.south(1), Blocks.BRICKS);
        assertTrue(DebugCommand.describe(level, FURNACE).startsWith("No match at 3, 70, 5"));
    }
}
