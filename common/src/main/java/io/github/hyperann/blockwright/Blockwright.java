package io.github.hyperann.blockwright;

import io.github.hyperann.blockwright.platform.PlatformHelper;
import io.github.hyperann.blockwright.platform.Services;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Shared entry point. Everything in the {@code common} project may only use vanilla
 * Minecraft classes, so it runs unchanged on Fabric and NeoForge.
 */
public final class Blockwright {

    public static final String MOD_ID = "blockwright";
    public static final String MOD_NAME = "Blockwright";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_NAME);

    private Blockwright() {
    }

    /** Called once by each loader's entry point. */
    public static void init() {
        PlatformHelper platform = Services.PLATFORM;
        LOG.info("{} initialised on {} ({})", MOD_NAME, platform.getPlatformName(), platform.getEnvironmentName());
    }
}
