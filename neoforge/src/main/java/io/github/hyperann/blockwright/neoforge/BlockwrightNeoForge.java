package io.github.hyperann.blockwright.neoforge;

import io.github.hyperann.blockwright.Blockwright;
import io.github.hyperann.blockwright.debug.DebugCommand;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@Mod(Blockwright.MOD_ID)
public final class BlockwrightNeoForge {

    public BlockwrightNeoForge(IEventBus modEventBus) {
        Blockwright.init();

        // /blockwright check is a development aid and is left out of real installs
        if (!FMLLoader.getCurrent().isProduction()) {
            NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                    DebugCommand.register(event.getDispatcher()));
        }
    }
}
