package dev.formwork.fabric;

import dev.formwork.Formwork;
import net.fabricmc.api.ModInitializer;

public final class FormworkFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        Formwork.init();
    }
}
