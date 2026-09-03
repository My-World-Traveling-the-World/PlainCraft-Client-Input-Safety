package local.plaincraft.inputsafety.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Exposure can briefly render with a camera that has no focused entity while
 * switching from the camera-stand view back to the player. ResourcefulLib's
 * injected fog handlers dereference that entity unconditionally. Skip the
 * affected frame instead of allowing the render thread to crash.
 */
@Pseudo
@Mixin(value = FogRenderer.class, priority = 2000)
public abstract class ResourcefulLibFogSafetyMixin {
    @Inject(method = "setupColor", at = @At("HEAD"), cancellable = true)
    private static void plaincraft$guardResourcefulColor(Camera camera, float tickDelta,
                                                           ClientLevel level, int renderDistance,
                                                           float darkenWorldAmount, CallbackInfo ci) {
        if (camera != null && camera.getEntity() == null) {
            ci.cancel();
        }
    }

    @Inject(method = "setupFog", at = @At("HEAD"), cancellable = true)
    private static void plaincraft$guardResourcefulFog(Camera camera, FogRenderer.FogMode mode,
                                                        float viewDistance, boolean thickFog,
                                                        float tickDelta, CallbackInfo ci) {
        if (camera != null && camera.getEntity() == null) {
            ci.cancel();
        }
    }

}
