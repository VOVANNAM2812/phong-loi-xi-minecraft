package vn.plx.mixin;

import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.plx.Storm;

@Mixin(ServerPlayNetworkHandler.class)
abstract class ServerMoveMixin {
    @Shadow public ServerPlayerEntity player;
    @Shadow private boolean floating;
    @Shadow private Vec3d requestedTeleportPos;

    // Netty still enters vanilla to enqueue the packet. Only the main thread owns flight.
    @Inject(method="onPlayerMove",at=@At("HEAD"),cancellable=true)
    private void plx$lookOnly(PlayerMoveC2SPacket packet,CallbackInfo ci) {
        if (!player.getServer().isOnThread() || !player.hasAttached(Storm.TARGET)
            || player.hasVehicle() || requestedTeleportPos!=null) return;
        float yaw=packet.getYaw(player.getYaw()),pitch=packet.getPitch(player.getPitch());
        if (!Float.isFinite(yaw) || !Float.isFinite(pitch)) return;
        player.setYaw(MathHelper.wrapDegrees(yaw));
        player.setPitch(MathHelper.clamp(pitch,-90f,90f));
        floating=false;
        ci.cancel();
    }
}
