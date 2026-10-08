package dev.smoothfov.config;

import dev.smoothfov.core.SmoothFovRuntime;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public final class SmoothFovConfigScreen {
    private SmoothFovConfigScreen() {
    }

    public static Screen create(Screen parent) {
        SmoothFovConfig cfg = SmoothFovRuntime.configCopy();
        SmoothFovConfig def = new SmoothFovConfig();

        ConfigBuilder builder = ConfigBuilder.create()
            .setParentScreen(parent)
            .setTitle(text("title"))
            .setSavingRunnable(() -> SmoothFovRuntime.saveAndApply(cfg));
        ConfigEntryBuilder eb = builder.entryBuilder();

        ConfigCategory feel = builder.getOrCreateCategory(text("category.feel"));
        feel.addEntry(eb.startBooleanToggle(text("enabled"), cfg.enabled)
            .setDefaultValue(def.enabled)
            .setTooltip(tooltip("enabled"))
            .setSaveConsumer(v -> cfg.enabled = v)
            .build());
        addDouble(feel, eb, "smoothing", cfg.smoothingSeconds, def.smoothingSeconds, 0.05, 2.0, v -> cfg.smoothingSeconds = v);
        addDouble(feel, eb, "zoom_smoothing", cfg.zoomSmoothingMultiplier, def.zoomSmoothingMultiplier, 0.2, 2.0, v -> cfg.zoomSmoothingMultiplier = v);
        addDouble(feel, eb, "motion_filtering", cfg.motionFilteringSeconds, def.motionFilteringSeconds, 0.01, 0.5, v -> cfg.motionFilteringSeconds = v);
        addDouble(feel, eb, "vanilla_weight", cfg.vanillaEffectWeight, def.vanillaEffectWeight, 0.0, 1.0, v -> cfg.vanillaEffectWeight = v);

        ConfigCategory movement = builder.getOrCreateCategory(text("category.movement"));
        addDouble(movement, eb, "speed", cfg.speedInfluence, def.speedInfluence, -20.0, 20.0, v -> cfg.speedInfluence = v);
        addDouble(movement, eb, "height", cfg.heightInfluence, def.heightInfluence, -15.0, 15.0, v -> cfg.heightInfluence = v);
        addDouble(movement, eb, "vertical", cfg.verticalInfluence, def.verticalInfluence, -15.0, 15.0, v -> cfg.verticalInfluence = v);

        ConfigCategory situations = builder.getOrCreateCategory(text("category.situations"));
        addDouble(situations, eb, "sprint", cfg.sprintBoost, def.sprintBoost, -15.0, 15.0, v -> cfg.sprintBoost = v);
        addDouble(situations, eb, "elytra", cfg.elytraBoost, def.elytraBoost, -20.0, 20.0, v -> cfg.elytraBoost = v);
        addDouble(situations, eb, "swimming", cfg.swimmingBoost, def.swimmingBoost, -15.0, 15.0, v -> cfg.swimmingBoost = v);
        addDouble(situations, eb, "underwater", cfg.underwaterPenalty, def.underwaterPenalty, -15.0, 15.0, v -> cfg.underwaterPenalty = v);
        addDouble(situations, eb, "riding", cfg.ridingBoost, def.ridingBoost, -15.0, 15.0, v -> cfg.ridingBoost = v);

        ConfigCategory limits = builder.getOrCreateCategory(text("category.limits"));
        addDouble(limits, eb, "min_fov", cfg.minFov, def.minFov, 1.0, 179.0, v -> cfg.minFov = v);
        addDouble(limits, eb, "max_fov", cfg.maxFov, def.maxFov, 1.0, 179.0, v -> cfg.maxFov = v);

        return builder.build();
    }

    private static void addDouble(ConfigCategory category, ConfigEntryBuilder eb,
                                  String key, double value, double defaultValue,
                                  double min, double max, Consumer<Double> setter) {
        category.addEntry(eb.startDoubleField(text(key), value)
            .setDefaultValue(defaultValue)
            .setMin(min)
            .setMax(max)
            .setTooltip(tooltip(key))
            .setSaveConsumer(setter)
            .build());
    }

    private static Component text(String key) {
        return Component.translatable("smoothfov.config." + key);
    }

    private static Component tooltip(String key) {
        return Component.translatable("smoothfov.config." + key + ".tooltip");
    }
}
