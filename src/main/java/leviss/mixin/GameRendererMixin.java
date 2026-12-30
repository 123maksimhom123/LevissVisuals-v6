package leviss.mixin;

import leviss.Effects;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getProjectionMatrix", at = @At("RETURN"))
    private void leviss$projection(CallbackInfoReturnable<Matrix4f> cir) {
        Matrix4f m = cir.getReturnValue();
        m.m00(m.m00() * Effects.scaleX());
        m.m11(m.m11() * Effects.scaleY());
    }

    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void leviss$frame(CallbackInfo ci) {
        Effects.update();
    }

    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void leviss$shaders(CallbackInfo ci) {
        Effects.apply();
    }
}
