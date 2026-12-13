package vn.plx;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.test.*;
import net.minecraft.util.Hand;
import net.minecraft.util.math.*;
import net.minecraft.world.GameMode;

public class SurvivalTest implements FabricGameTest {
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,batchId="seal")
    public void unlockAndStrike(TestContext ctx) {
        var w=ctx.getWorld();
        var profile=new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"plx-survival");
        var login=net.minecraft.server.network.ConnectedClientData.createDefault(profile,false);
        var p=new net.minecraft.server.network.ServerPlayerEntity(w.getServer(),w,profile,login.syncedOptions());
        var connection=new net.minecraft.network.ClientConnection(net.minecraft.network.NetworkSide.SERVERBOUND);
        new io.netty.channel.embedded.EmbeddedChannel(connection);
        w.getServer().getPlayerManager().onPlayerConnect(connection,p,login);
        p.changeGameMode(GameMode.CREATIVE);
        ctx.assertTrue(Flight.allowed(p),"creative unavailable");
        p.changeGameMode(GameMode.SURVIVAL);
        ctx.assertTrue(!Flight.allowed(p),"locked player passed");
        p.setStackInHand(Hand.MAIN_HAND,new ItemStack(Storm.SEAL));
        Storm.SEAL.use(w,p,Hand.MAIN_HAND);
        ctx.assertTrue(p.getMainHandStack().isEmpty() && Flight.allowed(p),"seal failed");
        var reserve=new Reserve(92,4,0,0);
        p.setAttached(Storm.POWER,reserve);
        var data=p.writeNbt(new NbtCompound());
        p.removeAttached(Storm.UNLOCK);
        p.removeAttached(Storm.POWER);
        p.readNbt(data);
        ctx.assertTrue(Flight.allowed(p) && reserve.equals(p.getAttached(Storm.POWER)),"NBT restore");
        p.setPosition(ctx.getAbsolutePos(new BlockPos(1,14,1)).toCenterPos());
        p.setPitch(0);p.setYaw(0);
        var waiting=new Flight(p);
        waiting.active(Controls.BLINK,0,new Quarry.Budget(4096,192,2500000));
        ctx.assertTrue(!waiting.pose().has(Net.BLINKED) && waiting.pose().energy()==92,"pulse during cooldown");
        var cow=ctx.spawnEntity(EntityType.COW,1,14,4);
        cow.setPosition(p.getPos().add(0,1,3));
        float before=cow.getHealth();
        var flight=new Flight(p);
        flight.active(Controls.SHOT,1,new Quarry.Budget(4096,192,2500000));
        ctx.assertTrue(cow.getHealth()<before,"projectile missed");
        ctx.assertTrue(flight.pose().energy()==82,"debit");
        flight.active(Controls.SHOT,2,new Quarry.Budget(4096,192,2500000));
        ctx.assertTrue(flight.pose().energy()==82,"cooldown bypass");
        var other=ctx.spawnEntity(EntityType.COW,1,14,8);
        other.setPosition(p.getPos().add(0,1,8));
        w.setBlockState(BlockPos.ofFloored(p.getEyePos().add(0,0,10)),net.minecraft.block.Blocks.STONE.getDefaultState());
        for(int i=0;i<30;i++) flight.active(Controls.CHARGE,i+3,new Quarry.Budget(4096,192,2500000));
        ctx.assertTrue(other.getHealth()<other.getMaxHealth() && flight.pose().energy()==42,"storm failed");
        var packet=new net.minecraft.network.RegistryByteBuf(io.netty.buffer.Unpooled.buffer(),w.getRegistryManager());
        try {
            var pose=new Net.Pose(p.getId(),Net.ACTIVE|Net.FAST|Net.BLINKED,2400,0,p.getPos(),
                new Vec3d(0,0,2.5),new Posture(179,85,-19));
            Net.Pose.CODEC.encode(packet,pose);
            ctx.assertTrue(pose.equals(Net.Pose.CODEC.decode(packet)) && !packet.isReadable(),"observer pose codec");
        } finally {packet.release();}
        flight.stop();
        // A clear lane over the test structure, using the same Survival player.
        p.setPosition(ctx.getAbsolutePos(new BlockPos(1,32,1)).toCenterPos());
        p.setAttached(Storm.POWER,Reserve.FULL);
        var dash=new Flight(p);
        for(int i=0;i<10;i++) dash.active(Controls.BOOST,i,new Quarry.Budget(4096,192,2500000));
        double speed=dash.pose().motion().z;
        var start=p.getPos();
        int costBefore=dash.pose().energy();
        dash.active(Controls.BOOST|Controls.BLINK,10,new Quarry.Budget(4096,192,2500000));
        ctx.assertTrue(dash.pose().has(Net.BLINKED) && dash.pose().has(Net.FAST),"combo flags");
        ctx.assertTrue(speed>2.4 && dash.pose().motion().z>=speed,"blink lost boost momentum");
        ctx.assertTrue(Math.abs(p.getZ()-start.z-20-dash.pose().motion().z)<.001,"jump and boost step");
        ctx.assertTrue(dash.pose().energy()==costBefore-19,"combo cost");
        dash.stop();
        ctx.complete();
    }
}
