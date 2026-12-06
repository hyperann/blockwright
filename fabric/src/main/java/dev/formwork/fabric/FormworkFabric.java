package dev.formwork.fabric;

import dev.formwork.Formwork;
import dev.formwork.debug.DebugCommand;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.api.ModInitializer;

public final class FormworkFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        Formwork.init();

        // /formwork check is a development aid and is left out of real installs
        if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
            CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
                    DebugCommand.register(dispatcher));
        }
    }
}
