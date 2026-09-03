package local.plaincraft.inputsafety.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InputConstants.class)
public abstract class InvalidGlfwKeyMixin {
    private static final Logger PLAINCRAFT_LOGGER = LoggerFactory.getLogger("PlainCraft Input Safety");
    private static final AtomicBoolean PLAINCRAFT_LOGGED = new AtomicBoolean();

    @Inject(method = "isKeyDown", at = @At("HEAD"), cancellable = true)
    private static void plaincraft$rejectInvalidKey(long window, int key,
                                                    CallbackInfoReturnable<Boolean> cir) {
        if (key >= 0) return;
        if (PLAINCRAFT_LOGGED.compareAndSet(false, true)) {
            PLAINCRAFT_LOGGER.info("Ignored invalid GLFW key code {} before polling", key);
        }
        cir.setReturnValue(false);
    }
}
