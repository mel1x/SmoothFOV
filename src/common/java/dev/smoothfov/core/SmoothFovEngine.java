package dev.smoothfov.core;

import dev.smoothfov.config.SmoothFovConfig;

public final class SmoothFovEngine {
    private static final double ZOOM_ENTER_RATIO = 0.55;
    private static final double ZOOM_EXIT_RATIO = 0.985;

    private double currentFov;
    private double fovVelocity;
    private double filteredHorizontalSpeed;
    private double filteredVerticalSpeed;
    private long lastNanos;
    private boolean initialized;
    private boolean zoomActive;

    public double update(
        double vanillaFov,
        double baseFov,
        FovContext context,
        SmoothFovConfig config,
        long now
    ) {
        if (!config.enabled || !Double.isFinite(vanillaFov) || !Double.isFinite(baseFov)) {
            reset();
            return vanillaFov;
        }

        if (!initialized) {
            initialized = true;
            currentFov = vanillaFov;
            fovVelocity = 0.0;
            filteredHorizontalSpeed = context.horizontalSpeed;
            filteredVerticalSpeed = context.verticalSpeed;
            lastNanos = now;
        }

        double elapsed = (now - lastNanos) / 1_000_000_000.0;
        lastNanos = now;
        updateZoomState(vanillaFov, baseFov);

        if (elapsed <= 0.0) {
            return currentFov;
        }
        if (elapsed > 0.5) {
            elapsed = 1.0 / 20.0;
        }

        double inputAlpha = 1.0 - Math.exp(-elapsed / config.motionFilteringSeconds);
        filteredHorizontalSpeed += (context.horizontalSpeed - filteredHorizontalSpeed) * inputAlpha;
        filteredVerticalSpeed += (context.verticalSpeed - filteredVerticalSpeed) * inputAlpha;

        double target = targetFov(
            vanillaFov,
            baseFov,
            context,
            config,
            filteredHorizontalSpeed,
            filteredVerticalSpeed,
            zoomActive
        );

        double smoothing = config.smoothingSeconds;
        if (target < currentFov) {
            smoothing *= config.zoomSmoothingMultiplier;
        }

        currentFov = smoothDamp(currentFov, target, smoothing, elapsed);

        double clamped = clamp(currentFov, config.minFov, config.maxFov);
        if (clamped != currentFov) {
            currentFov = clamped;
            fovVelocity = 0.0;
        }
        return currentFov;
    }

    public void reset() {
        initialized = false;
        zoomActive = false;
        fovVelocity = 0.0;
        lastNanos = 0L;
    }

    static double targetFov(
        double vanillaFov,
        double baseFov,
        FovContext context,
        SmoothFovConfig config
    ) {
        return targetFov(
            vanillaFov,
            baseFov,
            context,
            config,
            context.horizontalSpeed,
            context.verticalSpeed,
            vanillaFov < baseFov * ZOOM_ENTER_RATIO
        );
    }

    private static double targetFov(
        double vanillaFov,
        double baseFov,
        FovContext context,
        SmoothFovConfig config,
        double horizontalSpeed,
        double verticalSpeed,
        boolean zoomActive
    ) {
        // Preserve a recognized zoom through its entire release. Without hysteresis, a smooth
        // zoom crosses the entry threshold on its way out and the target FOV jumps abruptly.
        if (zoomActive) {
            return clamp(vanillaFov, config.minFov, config.maxFov);
        }

        double target = baseFov + (vanillaFov - baseFov) * config.vanillaEffectWeight;

        // A bounded rational curve makes walking noticeable without unbounded FOV at high speed.
        double motion = Math.max(0.0, horizontalSpeed - 0.025);
        double speed = motion / (motion + 0.3125);
        target += speed * config.speedInfluence;

        // Around normal sea level this is neutral; caves pull in and high terrain opens up.
        double altitude = Math.tanh((context.height - 72.0) / 96.0);
        target += altitude * config.heightInfluence;

        // Fast falls and climbs feel more dynamic without a sudden kick.
        double vertical = Math.tanh(Math.abs(verticalSpeed) * 1.35);
        target += vertical * config.verticalInfluence;

        if (context.sprinting) {
            target += config.sprintBoost;
        }
        if (context.fallFlying) {
            target += config.elytraBoost;
        }
        if (context.swimming) {
            target += config.swimmingBoost;
        }
        if (context.underwater) {
            target -= config.underwaterPenalty;
        }
        if (context.passenger) {
            target += config.ridingBoost;
        }

        return clamp(target, config.minFov, config.maxFov);
    }

    private void updateZoomState(double vanillaFov, double baseFov) {
        if (!zoomActive) {
            zoomActive = vanillaFov < baseFov * ZOOM_ENTER_RATIO;
            return;
        }

        // Release only when the upstream zoom mod has essentially reached the normal FOV.
        // The small remaining difference is then below a visible one-frame step.
        if (vanillaFov >= baseFov * ZOOM_EXIT_RATIO) {
            zoomActive = false;
        }
    }

    private double smoothDamp(double current, double target, double smoothTime, double elapsed) {
        smoothTime = Math.max(0.001, smoothTime);
        double omega = 2.0 / smoothTime;
        double x = omega * elapsed;
        double decay = 1.0 / (1.0 + x + 0.48 * x * x + 0.235 * x * x * x);
        double change = current - target;
        double temporary = (fovVelocity + omega * change) * elapsed;
        fovVelocity = (fovVelocity - omega * temporary) * decay;
        double output = target + (change + temporary) * decay;

        // A critically damped response should never jump past the target.
        if ((target - current > 0.0) == (output > target)) {
            output = target;
            fovVelocity = 0.0;
        }
        return output;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
