package dev.phantom.visuals.mixin;

import dev.phantom.visuals.module.ModuleManager;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_757.class)
public abstract class GameRendererMixin {
    // method_3196 = GameRenderer#getFov(Camera, float, boolean) — в 1.21.4 возвращает float
    @Inject(method = "method_3196", at = @At("RETURN"), cancellable = true, remap = false)
    private void phantom$zoom(CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue((float) ModuleManager.ZOOM.apply(cir.getReturnValue()));
    }
}
