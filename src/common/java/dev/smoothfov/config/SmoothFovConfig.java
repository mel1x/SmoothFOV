package dev.smoothfov.config;

public final class SmoothFovConfig {
    public int configVersion = 3;
    public boolean enabled = true;

    /** Approximate response time in seconds. Higher values are softer. */
    public double smoothingSeconds = 0.14;
    public double zoomSmoothingMultiplier = 0.58;
    public double motionFilteringSeconds = 0.025;
    public double vanillaEffectWeight = 0.42;

    public double speedInfluence = 11.5;
    public double heightInfluence = 4.25;
    public double verticalInfluence = 3.4;

    public double sprintBoost = 2.25;
    public double elytraBoost = 9.0;
    public double swimmingBoost = 1.5;
    public double underwaterPenalty = 2.2;
    public double ridingBoost = 2.0;

    public double minFov = 10.0;
    public double maxFov = 125.0;

    public void validate() {
        configVersion = 3;
        smoothingSeconds = clamp(smoothingSeconds, 0.05, 5.0);
        zoomSmoothingMultiplier = clamp(zoomSmoothingMultiplier, 0.1, 3.0);
        motionFilteringSeconds = clamp(motionFilteringSeconds, 0.01, 1.0);
        vanillaEffectWeight = clamp(vanillaEffectWeight, 0.0, 1.0);
        speedInfluence = clamp(speedInfluence, -30.0, 30.0);
        heightInfluence = clamp(heightInfluence, -20.0, 20.0);
        verticalInfluence = clamp(verticalInfluence, -20.0, 20.0);
        sprintBoost = clamp(sprintBoost, -20.0, 20.0);
        elytraBoost = clamp(elytraBoost, -30.0, 30.0);
        swimmingBoost = clamp(swimmingBoost, -20.0, 20.0);
        underwaterPenalty = clamp(underwaterPenalty, -20.0, 20.0);
        ridingBoost = clamp(ridingBoost, -20.0, 20.0);
        minFov = clamp(minFov, 1.0, 179.0);
        maxFov = clamp(maxFov, minFov, 179.0);
    }

    public SmoothFovConfig copy() {
        SmoothFovConfig copy = new SmoothFovConfig();
        copy.configVersion = configVersion;
        copy.enabled = enabled;
        copy.smoothingSeconds = smoothingSeconds;
        copy.zoomSmoothingMultiplier = zoomSmoothingMultiplier;
        copy.motionFilteringSeconds = motionFilteringSeconds;
        copy.vanillaEffectWeight = vanillaEffectWeight;
        copy.speedInfluence = speedInfluence;
        copy.heightInfluence = heightInfluence;
        copy.verticalInfluence = verticalInfluence;
        copy.sprintBoost = sprintBoost;
        copy.elytraBoost = elytraBoost;
        copy.swimmingBoost = swimmingBoost;
        copy.underwaterPenalty = underwaterPenalty;
        copy.ridingBoost = ridingBoost;
        copy.minFov = minFov;
        copy.maxFov = maxFov;
        return copy;
    }

    public void applyResponsiveDefaults() {
        SmoothFovConfig defaults = new SmoothFovConfig();
        configVersion = defaults.configVersion;
        smoothingSeconds = defaults.smoothingSeconds;
        zoomSmoothingMultiplier = defaults.zoomSmoothingMultiplier;
        motionFilteringSeconds = defaults.motionFilteringSeconds;
        vanillaEffectWeight = defaults.vanillaEffectWeight;
        speedInfluence = defaults.speedInfluence;
        heightInfluence = defaults.heightInfluence;
        verticalInfluence = defaults.verticalInfluence;
        sprintBoost = defaults.sprintBoost;
        elytraBoost = defaults.elytraBoost;
        swimmingBoost = defaults.swimmingBoost;
        underwaterPenalty = defaults.underwaterPenalty;
        ridingBoost = defaults.ridingBoost;
        maxFov = defaults.maxFov;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
