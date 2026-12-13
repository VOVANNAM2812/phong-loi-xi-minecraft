package vn.plx;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.math.Vec3d;

public final class Net {
    public static final int ACTIVE=1, STILL=2, FAST=4, DRILL=8, CAST=16, BLINKED=32;
    public record Intent(int bits) implements CustomPayload {
        static final Id<Intent> ID=new Id<>(Storm.id("intent_v1"));
        static final PacketCodec<RegistryByteBuf,Intent> CODEC=PacketCodec.of(
            (v,b)->b.writeInt(v.bits), b->new Intent(b.readInt()));
        public Id<Intent> getId(){return ID;}
    }
    public record Pose(int player,int flags,int energy,int charge,Vec3d at,Vec3d motion,Posture body) implements CustomPayload {
        static final Id<Pose> ID=new Id<>(Storm.id("pose_v3"));
        static final PacketCodec<RegistryByteBuf,Pose> CODEC=PacketCodec.of((v,b)->{
            b.writeInt(v.player).writeByte(v.flags).writeShort(v.energy).writeByte(v.charge);
            b.writeVec3d(v.at); b.writeVec3d(v.motion);
            b.writeFloat(v.body.heading()).writeFloat(v.body.lean()).writeFloat(v.body.roll());
        },b->new Pose(b.readInt(),b.readByte(),b.readUnsignedShort(),b.readByte(),b.readVec3d(),b.readVec3d(),
            new Posture(b.readFloat(),b.readFloat(),b.readFloat())));
        public Id<Pose> getId(){return ID;}
        public boolean has(int mask){return (flags&mask)!=0;}
    }
    public record Flash(int type,int seed,Vec3d start,Vec3d end) implements CustomPayload {
        static final int ARC=0, RIFT=1, IMPACT=2, THUNDER=3, WARN=4, CANCEL=5;
        static final Id<Flash> ID=new Id<>(Storm.id("flash_v1"));
        static final PacketCodec<RegistryByteBuf,Flash> CODEC=PacketCodec.of((v,b)->{
            b.writeByte(v.type).writeInt(v.seed); b.writeVec3d(v.start); b.writeVec3d(v.end);
        },b->new Flash(b.readByte(),b.readInt(),b.readVec3d(),b.readVec3d()));
        public Id<Flash> getId(){return ID;}
    }
}
