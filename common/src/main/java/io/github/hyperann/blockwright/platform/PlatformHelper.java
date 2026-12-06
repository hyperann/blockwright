package io.github.hyperann.blockwright.platform;

/** Things common code needs to ask the mod loader. Implemented once per loader. */
public interface PlatformHelper {

    String getPlatformName();

    boolean isModLoaded(String modId);

    boolean isDevelopmentEnvironment();

    default String getEnvironmentName() {
        return isDevelopmentEnvironment() ? "development" : "production";
    }
}
