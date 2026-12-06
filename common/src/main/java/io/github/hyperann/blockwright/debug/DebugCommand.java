package io.github.hyperann.blockwright.debug;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.hyperann.blockwright.api.BlockMatcher;
import io.github.hyperann.blockwright.api.MultiblockMatch;
import io.github.hyperann.blockwright.api.MultiblockPattern;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Optional;

/**
 * {@code /blockwright check}: tries the example structure at the block the player is looking at.
 * The loaders only register this in a development environment, so it never reaches players.
 *
 * <p>The example structure is a furnace (the controller), two bricks in a row beside it,
 * and a glass block on top of the brick furthest from the furnace.
 */
public final class DebugCommand {

    private static MultiblockPattern example;

    private DebugCommand() {
    }

    /** Adds the command. Called by each loader's command registration event. */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("blockwright")
                .then(Commands.literal("check").executes(context -> check(context.getSource()))));
    }

    private static int check(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        HitResult hit = player.pick(player.blockInteractionRange(), 1.0F, false);
        if (hit.getType() != HitResult.Type.BLOCK) {
            source.sendFailure(Component.literal("Look at the furnace of the example structure, then run this again."));
            return 0;
        }
        BlockPos pos = ((BlockHitResult) hit).getBlockPos();
        Optional<MultiblockMatch> match = examplePattern().match(source.getLevel(), pos);
        Component message = Component.literal(describe(source.getLevel(), pos));
        if (match.isEmpty()) {
            source.sendFailure(message);
            return 0;
        }
        source.sendSuccess(() -> message, false);
        return 1;
    }

    /**
     * The chat message for checking the example structure at {@code pos}.
     *
     * @param level the world to look in
     * @param pos   where the controller is expected
     * @return a one-line result saying whether it matched, and in which rotation
     */
    public static String describe(BlockGetter level, BlockPos pos) {
        String where = pos.toShortString();
        return examplePattern().match(level, pos)
                .map(match -> "Matched at " + where + ": rotation " + match.rotation().name()
                        + ", " + match.positions().size() + " blocks")
                .orElse("No match at " + where + " (found " + level.getBlockState(pos).getBlock().getName().getString()
                        + "). Expected a furnace, two bricks in a row beside it, and glass on top of the far brick.");
    }

    /** The example structure. Built on first use, because blocks do not exist yet when classes load. */
    public static MultiblockPattern examplePattern() {
        if (example == null) {
            example = MultiblockPattern.builder()
                    .layer("CBB")
                    .layer("  G")
                    .where('B', BlockMatcher.block(Blocks.BRICKS))
                    .where('G', BlockMatcher.block(Blocks.GLASS))
                    .controller('C', BlockMatcher.block(Blocks.FURNACE))
                    .build();
        }
        return example;
    }
}
