package io.github.hyperann.blockwright.platform;

import java.util.ServiceLoader;

/**
 * Finds the loader-specific implementation of a common interface. Each loader project
 * names its implementation in {@code META-INF/services/<interface name>}.
 */
public final class Services {

    public static final PlatformHelper PLATFORM = load(PlatformHelper.class);

    private Services() {
    }

    public static <T> T load(Class<T> type) {
        return ServiceLoader.load(type, Services.class.getClassLoader())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No implementation found for " + type.getName()));
    }
}
