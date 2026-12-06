package io.github.hyperann.blockwright.fabric;

import io.github.hyperann.blockwright.Blockwright;
import io.github.hyperann.blockwright.debug.DebugCommand;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.api.ModInitializer;

public final class BlockwrightFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        Blockwright.init();

        // /blockwright check is a development aid and is left out of real installs
        if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
            CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
                    DebugCommand.register(dispatcher));
        }
    }
}
