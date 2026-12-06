package io.github.hyperann.blockwright.api;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Matches patterns against real block states in a {@link FakeLevel}. */
class MultiblockMatchingTest {

    /** Not at the origin, so a mix-up between offsets and world positions shows. */
    private static final BlockPos CONTROLLER = new BlockPos(10, 64, -7);

    @BeforeAll
    static void bootstrap() {
        FakeLevel.bootstrapMinecraft();
    }

    /**
     * A furnace with two bricks in a row beside it and glass on top of the far brick.
     * It has no symmetry, so it fits the world in exactly one rotation.
     */
    private static MultiblockPattern arm() {
        return MultiblockPattern.builder()
                .layer("CBB")
                .layer("  G")
                .where('B', BlockMatcher.block(Blocks.BRICKS))
                .where('G', BlockMatcher.block(Blocks.GLASS))
                .controller('C', BlockMatcher.block(Blocks.FURNACE))
                .build();
    }

    /** Builds the arm in the world with the bricks running in {@code direction} from the controller. */
    private static FakeLevel buildArm(Direction direction) {
        return new FakeLevel()
                .set(CONTROLLER, Blocks.FURNACE)
                .set(CONTROLLER.relative(direction, 1), Blocks.BRICKS)
                .set(CONTROLLER.relative(direction, 2), Blocks.BRICKS)
                .set(CONTROLLER.relative(direction, 2).above(), Blocks.GLASS);
    }

    /** The pattern is written with the bricks running east; this is where each rotation sends them. */
    private static Direction armDirection(Rotation rotation) {
        return switch (rotation) {
            case NONE -> Direction.EAST;
            case CLOCKWISE_90 -> Direction.SOUTH;
            case CLOCKWISE_180 -> Direction.WEST;
            case COUNTERCLOCKWISE_90 -> Direction.NORTH;
        };
    }

    @ParameterizedTest
    @EnumSource(Rotation.class)
    void findsStructureInEveryRotation(Rotation rotation) {
        Direction direction = armDirection(rotation);
        MultiblockPattern pattern = arm();

        MultiblockMatch match = pattern.match(buildArm(direction), CONTROLLER).orElseThrow();

        assertEquals(rotation, match.rotation());
        assertEquals(CONTROLLER, match.controllerPos());
        assertSame(pattern, match.pattern());
        assertEquals(Set.of(
                        CONTROLLER,
                        CONTROLLER.relative(direction, 1),
                        CONTROLLER.relative(direction, 2),
                        CONTROLLER.relative(direction, 2).above()),
                Set.copyOf(match.positions()));
        assertEquals(4, match.positions().size());
    }

    @ParameterizedTest
    @EnumSource(Rotation.class)
    void singleRotationMatchOnlyAcceptsThatRotation(Rotation built) {
        FakeLevel level = buildArm(armDirection(built));
        for (Rotation asked : Rotation.values()) {
            assertEquals(asked == built, arm().match(level, CONTROLLER, asked).isPresent(),
                    "built " + built + ", asked " + asked);
        }
    }

    @Test
    void emptyWorldDoesNotMatch() {
        assertTrue(arm().match(new FakeLevel(), CONTROLLER).isEmpty());
    }

    @Test
    void wrongBlockDoesNotMatch() {
        FakeLevel level = buildArm(Direction.EAST).set(CONTROLLER.east(1), Blocks.STONE);
        assertTrue(arm().match(level, CONTROLLER).isEmpty());
    }

    @Test
    void missingBlockDoesNotMatch() {
        FakeLevel level = buildArm(Direction.EAST).set(CONTROLLER.east(2).above(), Blocks.AIR);
        assertTrue(arm().match(level, CONTROLLER).isEmpty());
    }

    @Test
    void wrongControllerDoesNotMatch() {
        FakeLevel level = buildArm(Direction.EAST).set(CONTROLLER, Blocks.BLAST_FURNACE);
        assertTrue(arm().match(level, CONTROLLER).isEmpty());
    }

    @Test
    void matchingFromANonControllerBlockFails() {
        FakeLevel level = buildArm(Direction.EAST);
        assertTrue(arm().match(level, CONTROLLER.east(1)).isEmpty());
    }

    @Test
    void ignoredCellsAcceptAnything() {
        // The two ' ' cells of the top layer sit above the controller and the first brick.
        FakeLevel level = buildArm(Direction.EAST)
                .set(CONTROLLER.above(), Blocks.OBSIDIAN)
                .set(CONTROLLER.east(1).above(), Blocks.TNT);
        MultiblockMatch match = arm().match(level, CONTROLLER).orElseThrow();
        assertFalse(match.positions().contains(CONTROLLER.above()));
        assertEquals(4, match.positions().size());
    }

    @Test
    void blocksOutsideThePatternAreIgnored() {
        FakeLevel level = buildArm(Direction.EAST)
                .set(CONTROLLER.west(), Blocks.BRICKS)
                .set(CONTROLLER.east(3), Blocks.BRICKS)
                .set(CONTROLLER.below(), Blocks.GLASS);
        assertEquals(Rotation.NONE, arm().match(level, CONTROLLER).orElseThrow().rotation());
    }

    @Test
    void symmetricStructureReportsTheFirstRotation() {
        MultiblockPattern cross = MultiblockPattern.builder()
                .layer(" B ",
                       "BCB",
                       " B ")
                .where('B', BlockMatcher.block(Blocks.BRICKS))
                .controller('C', BlockMatcher.block(Blocks.FURNACE))
                .build();
        FakeLevel level = new FakeLevel().set(CONTROLLER, Blocks.FURNACE);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            level.set(CONTROLLER.relative(direction), Blocks.BRICKS);
        }
        assertEquals(Rotation.NONE, cross.match(level, CONTROLLER).orElseThrow().rotation());
    }

    /** A 3x3x3 brick shell with the controller in the middle of the south wall and a hollow centre. */
    private static MultiblockPattern hollowCube() {
        return MultiblockPattern.builder()
                .layer("BBB", "BBB", "BBB")
                .layer("BBB", "B_B", "BCB")
                .layer("BBB", "BBB", "BBB")
                .where('B', BlockMatcher.block(Blocks.BRICKS))
                .where('_', BlockMatcher.air())
                .controller('C', BlockMatcher.block(Blocks.FURNACE))
                .build();
    }

    private static FakeLevel buildHollowCube() {
        FakeLevel level = new FakeLevel();
        BlockPos centre = CONTROLLER.north();
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-1, -1, -1), centre.offset(1, 1, 1))) {
            level.set(pos, Blocks.BRICKS);
        }
        return level.set(centre, Blocks.AIR).set(CONTROLLER, Blocks.FURNACE);
    }

    @Test
    void hollowCubeMatchesWithAllTwentySevenPositions() {
        MultiblockMatch match = hollowCube().match(buildHollowCube(), CONTROLLER).orElseThrow();
        assertEquals(Rotation.NONE, match.rotation());
        assertEquals(27, Set.copyOf(match.positions()).size());
    }

    @Test
    void airMatcherRejectsAFilledCentre() {
        FakeLevel level = buildHollowCube().set(CONTROLLER.north(), Blocks.BRICKS);
        assertTrue(hollowCube().match(level, CONTROLLER).isEmpty());
    }

    @Test
    void stateMatcherChecksBlockProperties() {
        MultiblockPattern lit = MultiblockPattern.builder()
                .layer("C")
                .controller('C', BlockMatcher.state(state ->
                        state.is(Blocks.FURNACE) && state.getValue(AbstractFurnaceBlock.LIT)))
                .build();

        FakeLevel unlit = new FakeLevel().set(CONTROLLER, Blocks.FURNACE);
        FakeLevel burning = new FakeLevel().set(CONTROLLER,
                Blocks.FURNACE.defaultBlockState().setValue(AbstractFurnaceBlock.LIT, true));

        assertTrue(lit.match(unlit, CONTROLLER).isEmpty());
        assertTrue(lit.match(burning, CONTROLLER).isPresent());
    }

    @Test
    void orAcceptsEitherBlock() {
        MultiblockPattern pattern = MultiblockPattern.builder()
                .layer("CW")
                .where('W', BlockMatcher.block(Blocks.BRICKS).or(BlockMatcher.block(Blocks.STONE_BRICKS)))
                .controller('C', BlockMatcher.block(Blocks.FURNACE))
                .build();

        for (var wall : new net.minecraft.world.level.block.Block[]{Blocks.BRICKS, Blocks.STONE_BRICKS}) {
            FakeLevel level = new FakeLevel().set(CONTROLLER, Blocks.FURNACE).set(CONTROLLER.east(), wall);
            assertTrue(pattern.match(level, CONTROLLER).isPresent(), wall.toString());
        }
        FakeLevel wrong = new FakeLevel().set(CONTROLLER, Blocks.FURNACE).set(CONTROLLER.east(), Blocks.DIRT);
        assertTrue(pattern.match(wrong, CONTROLLER).isEmpty());
    }

    @Test
    void anyMatcherAcceptsAirAndBlocks() {
        MultiblockPattern pattern = MultiblockPattern.builder()
                .layer("C?")
                .where('?', BlockMatcher.any())
                .controller('C', BlockMatcher.block(Blocks.FURNACE))
                .build();

        FakeLevel level = new FakeLevel().set(CONTROLLER, Blocks.FURNACE);
        Optional<MultiblockMatch> withAir = pattern.match(level, CONTROLLER);
        assertTrue(withAir.isPresent());
        // Unlike ' ', an any() cell is part of the structure.
        assertTrue(withAir.get().positions().contains(CONTROLLER.east()));
        assertTrue(pattern.match(level.set(CONTROLLER.east(), Blocks.DIRT), CONTROLLER).isPresent());
    }
}
