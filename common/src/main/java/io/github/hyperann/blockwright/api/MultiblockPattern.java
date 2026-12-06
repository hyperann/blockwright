package io.github.hyperann.blockwright.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Rotation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The shape of a multiblock, described relative to its controller block.
 *
 * <pre>{@code
 * MultiblockPattern furnace = MultiblockPattern.builder()
 *         .layer("BBB",
 *                "BBB",
 *                "BCB")          // bottom layer, controller in the front wall
 *         .layer("BBB",
 *                "B B",          // ' ' is ignored
 *                "BBB")
 *         .where('B', BlockMatcher.block(Blocks.BRICKS))
 *         .controller('C', BlockMatcher.block(MyBlocks.CONTROLLER))
 *         .build();
 *
 * Optional<MultiblockMatch> match = furnace.match(level, controllerPos);
 * }</pre>
 *
 * Layers are listed bottom to top. Inside a layer, rows run north to south and the
 * characters of a row run west to east. Matching tries all four horizontal rotations.
 */
public final class MultiblockPattern {

    /** One block of the pattern: where it is relative to the controller, and what it must be. */
    public record Entry(BlockPos offset, BlockMatcher matcher) {
    }

    private final List<Entry> entries;

    private MultiblockPattern(List<Entry> entries) {
        this.entries = List.copyOf(entries);
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Every block of the pattern, unrotated. The controller is at offset (0, 0, 0). */
    public List<Entry> entries() {
        return entries;
    }

    /** Block offsets from the controller after turning the pattern by {@code rotation}. */
    public List<BlockPos> offsets(Rotation rotation) {
        List<BlockPos> result = new ArrayList<>(entries.size());
        for (Entry entry : entries) {
            result.add(entry.offset().rotate(rotation));
        }
        return result;
    }

    /** Looks for this structure around {@code controllerPos}, trying each horizontal rotation. */
    public Optional<MultiblockMatch> match(BlockGetter level, BlockPos controllerPos) {
        for (Rotation rotation : Rotation.values()) {
            Optional<MultiblockMatch> match = match(level, controllerPos, rotation);
            if (match.isPresent()) {
                return match;
            }
        }
        return Optional.empty();
    }

    /** Looks for this structure around {@code controllerPos} in one specific rotation. */
    public Optional<MultiblockMatch> match(BlockGetter level, BlockPos controllerPos, Rotation rotation) {
        List<BlockPos> positions = new ArrayList<>(entries.size());
        for (Entry entry : entries) {
            BlockPos pos = controllerPos.offset(entry.offset().rotate(rotation));
            if (!entry.matcher().matches(level, pos, level.getBlockState(pos))) {
                return Optional.empty();
            }
            positions.add(pos);
        }
        return Optional.of(new MultiblockMatch(this, controllerPos, rotation, List.copyOf(positions)));
    }

    public static final class Builder {

        private final List<String[]> layers = new ArrayList<>();
        private final Map<Character, BlockMatcher> matchers = new HashMap<>();
        private Character controllerSymbol;

        private Builder() {
        }

        /** Adds the next layer up. All layers must have the same size. */
        public Builder layer(String... rows) {
            if (rows.length == 0) {
                throw new IllegalArgumentException("A layer needs at least one row");
            }
            for (String row : rows) {
                if (row.length() != rows[0].length()) {
                    throw new IllegalArgumentException("All rows of a layer must have the same length");
                }
            }
            if (!layers.isEmpty()) {
                String[] first = layers.get(0);
                if (first.length != rows.length || first[0].length() != rows[0].length()) {
                    throw new IllegalArgumentException("All layers must have the same size");
                }
            }
            layers.add(rows.clone());
            return this;
        }

        /** Says what a character in the layers stands for. */
        public Builder where(char symbol, BlockMatcher matcher) {
            if (symbol == ' ') {
                throw new IllegalArgumentException("' ' always means 'ignored' and can not be redefined");
            }
            matchers.put(symbol, matcher);
            return this;
        }

        /** Like {@link #where}, and marks the character as the controller. It must appear exactly once. */
        public Builder controller(char symbol, BlockMatcher matcher) {
            where(symbol, matcher);
            controllerSymbol = symbol;
            return this;
        }

        public MultiblockPattern build() {
            if (controllerSymbol == null) {
                throw new IllegalStateException("No controller defined, call controller(symbol, matcher)");
            }
            BlockPos controller = null;
            for (int y = 0; y < layers.size(); y++) {
                String[] rows = layers.get(y);
                for (int z = 0; z < rows.length; z++) {
                    for (int x = 0; x < rows[z].length(); x++) {
                        if (rows[z].charAt(x) == controllerSymbol) {
                            if (controller != null) {
                                throw new IllegalStateException("Controller '" + controllerSymbol + "' appears more than once");
                            }
                            controller = new BlockPos(x, y, z);
                        }
                    }
                }
            }
            if (controller == null) {
                throw new IllegalStateException("Controller '" + controllerSymbol + "' does not appear in any layer");
            }

            List<Entry> entries = new ArrayList<>();
            for (int y = 0; y < layers.size(); y++) {
                String[] rows = layers.get(y);
                for (int z = 0; z < rows.length; z++) {
                    for (int x = 0; x < rows[z].length(); x++) {
                        char symbol = rows[z].charAt(x);
                        if (symbol == ' ') {
                            continue;
                        }
                        BlockMatcher matcher = matchers.get(symbol);
                        if (matcher == null) {
                            throw new IllegalStateException("No matcher defined for '" + symbol + "'");
                        }
                        entries.add(new Entry(new BlockPos(x, y, z).subtract(controller), matcher));
                    }
                }
            }
            return new MultiblockPattern(entries);
        }
    }
}
