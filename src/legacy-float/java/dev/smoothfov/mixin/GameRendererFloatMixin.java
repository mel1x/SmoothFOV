package dev.smoothfov.mixin;

import dev.smoothfov.core.MinecraftFovContext;
import dev.smoothfov.core.SmoothFovRuntime;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = GameRenderer.class, priority = 900)
abstract class GameRendererFloatMixin {
    @ModifyReturnValue(method = "getFov", at = @At("RETURN"))
    private float smoothfov$softenFov(
        float original,
        Camera camera,
        float tickDelta,
        boolean changingFov
    ) {
        if (!changingFov) {
            return original;
        }

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            SmoothFovRuntime.reset();
            return original;
        }

        double baseFov = minecraft.options.fov().get();
        return (float) SmoothFovRuntime.apply(
            original,
            baseFov,
            MinecraftFovContext.capture(player)
        );
    }
}
