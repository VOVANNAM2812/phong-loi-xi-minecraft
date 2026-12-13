package vn.plx.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.plx.Storm;

@Mixin(PlayerEntity.class)
abstract class TravelMixin {
    @Inject(method="travel",at=@At("HEAD"),cancellable=true)
    private void plx$travel(Vec3d input,CallbackInfo ci) {
        PlayerEntity p=(PlayerEntity)(Object)this;
        Vec3d target=p.getAttached(Storm.TARGET);
        if (target==null || p.hasVehicle()) return;
        if (p.getWorld().isClient) p.setPosition(target);
        p.setVelocity(Vec3d.ZERO);
        p.fallDistance=0;
        ci.cancel();
    }
}
