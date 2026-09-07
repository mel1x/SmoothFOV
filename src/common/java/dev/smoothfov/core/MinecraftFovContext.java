package dev.smoothfov.core;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public final class MinecraftFovContext {
    private static final FovContext CAPTURED = new FovContext(0.0, 0.0, 0.0, false, false, false, false, false);

    private MinecraftFovContext() {
    }

    public static FovContext capture(LocalPlayer player) {
        Vec3 velocity = player.getDeltaMovement();
        double horizontalSpeed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);

        return CAPTURED.set(
            horizontalSpeed,
            velocity.y,
            player.getY(),
            player.isSprinting(),
            player.isFallFlying(),
            player.isSwimming(),
            player.isUnderWater(),
            player.isPassenger()
        );
    }
}
