package vn.plx.mixin.client;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.plx.BodyPose;

@Mixin(PlayerEntityRenderer.class)
abstract class BodyMixin {
    @Inject(method="setupTransforms(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/util/math/MatrixStack;FFFF)V",at=@At("TAIL"))
    private void plx$body(AbstractClientPlayerEntity player,MatrixStack matrices,float age,float yaw,
                          float partial,float scale,CallbackInfo ci) {
        BodyPose.rotate(player,matrices,yaw,partial);
    }
}
