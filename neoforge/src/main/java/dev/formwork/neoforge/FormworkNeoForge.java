package dev.formwork.neoforge;

import dev.formwork.Formwork;
import dev.formwork.debug.DebugCommand;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@Mod(Formwork.MOD_ID)
public final class FormworkNeoForge {

    public FormworkNeoForge(IEventBus modEventBus) {
        Formwork.init();

        // /formwork check is a development aid and is left out of real installs
        if (!FMLLoader.getCurrent().isProduction()) {
            NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                    DebugCommand.register(event.getDispatcher()));
        }
    }
}
