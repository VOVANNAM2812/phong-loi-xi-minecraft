package vn.plx.mixin.client;

import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.plx.BodyPose;

@Mixin(PlayerEntityModel.class)
abstract class LimbsMixin {
    @Inject(method="setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V",at=@At("TAIL"))
    private void plx$limbs(LivingEntity player,float stride,float amount,float time,float yaw,float pitch,CallbackInfo ci) {
        BodyPose.limbs(player,(PlayerEntityModel<?>)(Object)this,time-player.age);
    }
}
