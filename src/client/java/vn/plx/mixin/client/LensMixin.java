package vn.plx.mixin.client;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.plx.FlightCamera;

@Mixin(GameRenderer.class)
abstract class LensMixin {
    @Inject(method="getFov",at=@At("RETURN"),cancellable=true)
    private void plx$widen(Camera camera,float delta,boolean world,CallbackInfoReturnable<Double> cir) {
        if(world) cir.setReturnValue(FlightCamera.fieldOfView(delta,cir.getReturnValueD()));
    }
}
