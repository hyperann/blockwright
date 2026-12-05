package dev.formwork.neoforge;

import dev.formwork.Formwork;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Formwork.MOD_ID)
public final class FormworkNeoForge {

    public FormworkNeoForge(IEventBus modEventBus) {
        Formwork.init();
    }
}
