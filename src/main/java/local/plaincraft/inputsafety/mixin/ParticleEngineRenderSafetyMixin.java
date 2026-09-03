package local.plaincraft.inputsafety.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Sodium assumes every sheet particle has a resolved atlas sprite. A few
 * third-party light particles can reach the render loop before that happens.
 * Filter only that malformed particle at the engine boundary.
 */
@Mixin(ParticleEngine.class)
public abstract class ParticleEngineRenderSafetyMixin {
    private static final Logger LOGGER = LoggerFactory.getLogger("PlainCraft Client Input Safety");
    private static final AtomicBoolean LOGGED_NULL_SPRITE = new AtomicBoolean();

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/particle/Particle;render(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/client/Camera;F)V"
            )
    )
    private void plaincraft$renderOnlyResolvedParticle(Particle particle, VertexConsumer consumer,
                                                        Camera camera, float tickDelta) {
        if (particle instanceof TextureSheetParticle sheetParticle
                && ((TextureSheetParticleAccessor) (Object) sheetParticle).plaincraft$getSprite() == null) {
            if (LOGGED_NULL_SPRITE.compareAndSet(false, true)) {
                LOGGER.warn("Skipped a particle with no resolved atlas sprite: {}", particle.getClass().getName());
            }
            return;
        }
        particle.render(consumer, camera, tickDelta);
    }
}
