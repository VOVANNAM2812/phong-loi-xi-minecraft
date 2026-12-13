package vn.plx.mixin.client; import vn.plx.Wings;
import vn.plx.FlightCamera;

import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class ShakeMixin {
    // Vanilla clips the extended third-person boom against solid blocks.
    @ModifyArg(method="update",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/Camera;clipToSpace(F)F"),index=0)
    private float plx$pullBack(float distance) {
        return FlightCamera.distance((Camera)(Object)this,distance);
    }
    @Shadow protected abstract void setRotation(float yaw,float pitch);
    @Inject(method="update",at=@At("TAIL"))
    private void plx$shake(BlockView view, Entity focus,boolean third,boolean inverse,float tick,CallbackInfo ci) {
        float amp=(float)(Wings.shake());
        if (amp<.01f) return;
        Camera camera=(Camera)(Object)this;
        double t=Wings.clock+tick;
        setRotation(camera.getYaw()+amp*(float)Math.sin(2.4*t),camera.getPitch()+amp*(float)Math.cos(2.94*t));
    }
}
