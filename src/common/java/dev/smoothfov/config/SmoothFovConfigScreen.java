package dev.smoothfov.config;

import dev.smoothfov.core.SmoothFovRuntime;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class SmoothFovConfigScreen {
    private SmoothFovConfigScreen() {
    }

    public static Screen create(Screen parent) {
        SmoothFovConfig values = SmoothFovRuntime.configCopy();
        SmoothFovConfig defaults = new SmoothFovConfig();

        ConfigBuilder builder = ConfigBuilder.create()
            .setParentScreen(parent)
            .setTitle(text("title"))
            .setSavingRunnable(() -> SmoothFovRuntime.saveAndApply(values));
        ConfigEntryBuilder entries = builder.entryBuilder();

        ConfigCategory feel = builder.getOrCreateCategory(text("category.feel"));
        feel.addEntry(entries.startBooleanToggle(text("enabled"), values.enabled)
            .setDefaultValue(defaults.enabled)
            .setTooltip(tooltip("enabled"))
            .setSaveConsumer(value -> values.enabled = value)
            .build());
        feel.addEntry(entries.startDoubleField(text("smoothing"), values.smoothingSeconds)
            .setDefaultValue(defaults.smoothingSeconds)
            .setMin(0.05)
            .setMax(2.0)
            .setTooltip(tooltip("smoothing"))
            .setSaveConsumer(value -> values.smoothingSeconds = value)
            .build());
        feel.addEntry(entries.startDoubleField(text("zoom_smoothing"), values.zoomSmoothingMultiplier)
            .setDefaultValue(defaults.zoomSmoothingMultiplier)
            .setMin(0.2)
            .setMax(2.0)
            .setTooltip(tooltip("zoom_smoothing"))
            .setSaveConsumer(value -> values.zoomSmoothingMultiplier = value)
            .build());
        feel.addEntry(entries.startDoubleField(text("motion_filtering"), values.motionFilteringSeconds)
            .setDefaultValue(defaults.motionFilteringSeconds)
            .setMin(0.01)
            .setMax(0.5)
            .setTooltip(tooltip("motion_filtering"))
            .setSaveConsumer(value -> values.motionFilteringSeconds = value)
            .build());
        feel.addEntry(entries.startDoubleField(text("vanilla_weight"), values.vanillaEffectWeight)
            .setDefaultValue(defaults.vanillaEffectWeight)
            .setMin(0.0)
            .setMax(1.0)
            .setTooltip(tooltip("vanilla_weight"))
            .setSaveConsumer(value -> values.vanillaEffectWeight = value)
            .build());

        ConfigCategory movement = builder.getOrCreateCategory(text("category.movement"));
        movement.addEntry(entries.startDoubleField(text("speed"), values.speedInfluence)
            .setDefaultValue(defaults.speedInfluence)
            .setMin(-20.0)
            .setMax(20.0)
            .setTooltip(tooltip("speed"))
            .setSaveConsumer(value -> values.speedInfluence = value)
            .build());
        movement.addEntry(entries.startDoubleField(text("height"), values.heightInfluence)
            .setDefaultValue(defaults.heightInfluence)
            .setMin(-15.0)
            .setMax(15.0)
            .setTooltip(tooltip("height"))
            .setSaveConsumer(value -> values.heightInfluence = value)
            .build());
        movement.addEntry(entries.startDoubleField(text("vertical"), values.verticalInfluence)
            .setDefaultValue(defaults.verticalInfluence)
            .setMin(-15.0)
            .setMax(15.0)
            .setTooltip(tooltip("vertical"))
            .setSaveConsumer(value -> values.verticalInfluence = value)
            .build());

        ConfigCategory situations = builder.getOrCreateCategory(text("category.situations"));
        situations.addEntry(entries.startDoubleField(text("sprint"), values.sprintBoost)
            .setDefaultValue(defaults.sprintBoost)
            .setMin(-15.0)
            .setMax(15.0)
            .setTooltip(tooltip("sprint"))
            .setSaveConsumer(value -> values.sprintBoost = value)
            .build());
        situations.addEntry(entries.startDoubleField(text("elytra"), values.elytraBoost)
            .setDefaultValue(defaults.elytraBoost)
            .setMin(-20.0)
            .setMax(20.0)
            .setTooltip(tooltip("elytra"))
            .setSaveConsumer(value -> values.elytraBoost = value)
            .build());
        situations.addEntry(entries.startDoubleField(text("swimming"), values.swimmingBoost)
            .setDefaultValue(defaults.swimmingBoost)
            .setMin(-15.0)
            .setMax(15.0)
            .setTooltip(tooltip("swimming"))
            .setSaveConsumer(value -> values.swimmingBoost = value)
            .build());
        situations.addEntry(entries.startDoubleField(text("underwater"), values.underwaterPenalty)
            .setDefaultValue(defaults.underwaterPenalty)
            .setMin(-15.0)
            .setMax(15.0)
            .setTooltip(tooltip("underwater"))
            .setSaveConsumer(value -> values.underwaterPenalty = value)
            .build());
        situations.addEntry(entries.startDoubleField(text("riding"), values.ridingBoost)
            .setDefaultValue(defaults.ridingBoost)
            .setMin(-15.0)
            .setMax(15.0)
            .setTooltip(tooltip("riding"))
            .setSaveConsumer(value -> values.ridingBoost = value)
            .build());

        ConfigCategory limits = builder.getOrCreateCategory(text("category.limits"));
        limits.addEntry(entries.startDoubleField(text("min_fov"), values.minFov)
            .setDefaultValue(defaults.minFov)
            .setMin(1.0)
            .setMax(179.0)
            .setTooltip(tooltip("min_fov"))
            .setSaveConsumer(value -> values.minFov = value)
            .build());
        limits.addEntry(entries.startDoubleField(text("max_fov"), values.maxFov)
            .setDefaultValue(defaults.maxFov)
            .setMin(1.0)
            .setMax(179.0)
            .setTooltip(tooltip("max_fov"))
            .setSaveConsumer(value -> values.maxFov = value)
            .build());

        return builder.build();
    }

    private static Component text(String key) {
        return Component.translatable("smoothfov.config." + key);
    }

    private static Component tooltip(String key) {
        return Component.translatable("smoothfov.config." + key + ".tooltip");
    }
}
