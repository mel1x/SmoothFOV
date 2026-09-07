package dev.smoothfov;

import dev.smoothfov.config.ConfigManager;
import dev.smoothfov.core.SmoothFovRuntime;
import net.fabricmc.api.ClientModInitializer;

public final class SmoothFovClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SmoothFovRuntime.initialize(ConfigManager.create());
    }
}
