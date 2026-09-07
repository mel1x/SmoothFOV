package dev.smoothfov.core;

import dev.smoothfov.config.SmoothFovConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class SmoothFovEngineTest {
    private final SmoothFovConfig config = new SmoothFovConfig();

    @Test
    void neutralContextKeepsBaseFov() {
        assertEquals(70.0, target(context(0.0, 0.0, 72.0)), 0.0001);
    }

    @Test
    void speedAndElytraOpenTheView() {
        double standing = target(context(0.0, 0.0, 72.0));
        FovContext flying = new FovContext(1.2, -0.3, 120.0, true, true, false, false, false);
        assertTrue(target(flying) > standing + 10.0);
    }

    @Test
    void altitudeMovesFovInBothDirections() {
        double cave = target(context(0.0, 0.0, -32.0));
        double mountain = target(context(0.0, 0.0, 260.0));
        assertTrue(mountain > cave + 4.5);
    }

    @Test
    void underwaterContextNarrowsTheView() {
        FovContext dry = context(0.1, 0.0, 64.0);
        FovContext wet = new FovContext(0.1, 0.0, 64.0, false, false, false, true, false);
        assertTrue(target(wet) < target(dry));
    }

    @Test
    void strongVanillaZoomIsPreserved() {
        assertEquals(10.0, SmoothFovEngine.targetFov(10.0, 70.0, context(1.0, 1.0, 300.0), config), 0.0001);
    }

    @Test
    void smoothZoomReleaseStaysInZoomModePastTheEntryThreshold() {
        SmoothFovEngine engine = new SmoothFovEngine();
        FovContext standing = context(0.0, 0.0, 72.0);
        long now = 1_000_000_000L;

        engine.update(20.0, 70.0, standing, config, now);
        double releasedHalfway = 0.0;
        for (int frame = 0; frame < 180; frame++) {
            now += 16_666_667L;
            releasedHalfway = engine.update(50.0, 70.0, standing, config, now);
        }

        assertEquals(50.0, releasedHalfway, 0.01);
    }

    private double target(FovContext context) {
        return SmoothFovEngine.targetFov(70.0, 70.0, context, config);
    }

    private static FovContext context(double horizontalSpeed, double verticalSpeed, double height) {
        return new FovContext(horizontalSpeed, verticalSpeed, height, false, false, false, false, false);
    }
}
