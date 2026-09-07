package dev.smoothfov.core;

import dev.smoothfov.config.ConfigManager;
import dev.smoothfov.config.SmoothFovConfig;

public final class SmoothFovRuntime {
    private static final SmoothFovEngine ENGINE = new SmoothFovEngine();
    private static ConfigManager configManager;
    private static SmoothFovConfig config = new SmoothFovConfig();
    private static long nextConfigCheckNanos;

    private SmoothFovRuntime() {
    }

    public static void initialize(ConfigManager manager) {
        configManager = manager;
        config = manager.load();
        nextConfigCheckNanos = System.nanoTime() + 1_000_000_000L;
    }

    public static double apply(double vanillaFov, double baseFov, FovContext context) {
        long now = System.nanoTime();
        reloadConfigIfNeeded(now);
        return ENGINE.update(vanillaFov, baseFov, context, config, now);
    }

    public static void reset() {
        ENGINE.reset();
    }

    public static SmoothFovConfig configCopy() {
        return config.copy();
    }

    public static void saveAndApply(SmoothFovConfig newConfig) {
        newConfig.validate();
        config = newConfig.copy();
        if (configManager != null) {
            configManager.save(config);
        }
        ENGINE.reset();
    }

    private static void reloadConfigIfNeeded(long now) {
        if (configManager == null || now < nextConfigCheckNanos) {
            return;
        }

        nextConfigCheckNanos = now + 1_000_000_000L;
        if (configManager.changedOnDisk()) {
            config = configManager.load();
            ENGINE.reset();
            System.out.println("[SmoothFOV] Configuration reloaded");
        }
    }
}
