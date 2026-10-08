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
            elapsed = 0.05;
        }

        double inputAlpha = 1.0 - Math.exp(-elapsed / config.motionFilteringSeconds);
        filteredHorizontalSpeed += (context.horizontalSpeed - filteredHorizontalSpeed) * inputAlpha;
        filteredVerticalSpeed += (context.verticalSpeed - filteredVerticalSpeed) * inputAlpha;

        double target = calculateTarget(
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
        return calculateTarget(
            vanillaFov,
            baseFov,
            context,
            config,
            context.horizontalSpeed,
            context.verticalSpeed,
            vanillaFov < baseFov * ZOOM_ENTER_RATIO
        );
    }

    private static double calculateTarget(
        double vanillaFov,
        double baseFov,
        FovContext context,
        SmoothFovConfig config,
        double speedH,
        double speedV,
        boolean zoom
    ) {
        if (zoom) {
            return clamp(vanillaFov, config.minFov, config.maxFov);
        }

        double target = baseFov + (vanillaFov - baseFov) * config.vanillaEffectWeight;

        double motion = Math.max(0.0, speedH - 0.025);
        double speedFactor = motion / (motion + 0.3125);
        target += speedFactor * config.speedInfluence;

        double altitude = Math.tanh((context.height - 72.0) / 96.0);
        target += altitude * config.heightInfluence;

        double vertical = Math.tanh(Math.abs(speedV) * 1.35);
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
        if (zoomActive) {
            if (vanillaFov >= baseFov * ZOOM_EXIT_RATIO) {
                zoomActive = false;
            }
        } else if (vanillaFov < baseFov * ZOOM_ENTER_RATIO) {
            zoomActive = true;
        }
    }

    private double smoothDamp(double current, double target, double smoothTime, double dt) {
        smoothTime = Math.max(0.001, smoothTime);
        double omega = 2.0 / smoothTime;
        double x = omega * dt;
        double decay = 1.0 / (1.0 + x + 0.48 * x * x + 0.235 * x * x * x);
        double delta = current - target;
        double temp = (fovVelocity + omega * delta) * dt;
        fovVelocity = (fovVelocity - omega * temp) * decay;
        double result = target + (delta + temp) * decay;

        if ((target - current > 0.0) == (result > target)) {
            result = target;
            fovVelocity = 0.0;
        }
        return result;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
