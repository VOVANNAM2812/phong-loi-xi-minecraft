package vn.plx;

import java.util.*;
import vn.phongloixi.core.DestructionQueue;
import net.minecraft.util.Identifier;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.*;
import net.minecraft.particle.*;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.*;

/** Server thread only. Jobs hold a scan cursor, never a chunk ticket. */
final class Quarry {
    static final int GLOBAL_CAP=32768, LOCAL_CAP=8192;
    static final TagKey<Block> DENY=TagKey.of(RegistryKeys.BLOCK,Identifier.of("phongloixi","protected"));
    static final TagKey<Block> ALLOW=TagKey.of(RegistryKeys.BLOCK,Identifier.of("phongloixi","breakable"));
    private final ArrayDeque<Sweep> blasts=new ArrayDeque<>();
    private final DestructionQueue pending=new DestructionQueue(LOCAL_CAP);
    private Sweep tunnel;
    // The pending FIFO is drained before the next batch is scanned.
    private boolean tunnelBatch;
    private static int totalQueued;
    private int dust;
    static final class Budget {
        int scans, edits;
        long nanos;
        Budget(int scans,int edits,long nanos) {
            this.scans=scans; this.edits=edits; this.nanos=nanos;
        }
        boolean available(){return scans>0 && edits>0 && nanos>0;}
    }
    static final class Sweep {
        final Vec3d from,delta;
        final double length2,r2;
        final int x0,y0,x1,y1,z1;
        int x,y,z;
        Sweep(Vec3d a,Vec3d b,int radius) {
            from=a; delta=b.subtract(a); length2=delta.lengthSquared(); r2=radius*radius;
            x=x0=MathHelper.floor(Math.min(a.x,b.x))-radius;
            y=y0=MathHelper.floor(Math.min(a.y,b.y))-radius;
            z=MathHelper.floor(Math.min(a.z,b.z))-radius;
            x1=MathHelper.floor(Math.max(a.x,b.x))+radius;
            y1=MathHelper.floor(Math.max(a.y,b.y))+radius;
            z1=MathHelper.floor(Math.max(a.z,b.z))+radius;
        }
        boolean contains(double x,double y,double z) {
            double dx=x-from.x,dy=y-from.y,dz=z-from.z;
            double t=length2==0?0:Math.clamp((dx*delta.x+dy*delta.y+dz*delta.z)/length2,0,1);
            dx-=delta.x*t;dy-=delta.y*t;dz-=delta.z*t;
            return dx*dx+dy*dy+dz*dz<=r2;
        }
        boolean done(){return z>z1;}
        void advance(){
            if (++x>x1) {x=x0;if (++y>y1){y=y0;z++;}}
        }
    }
    static boolean loaded(ServerWorld w,Box b) {
        return b.minY>=w.getBottomY() && b.maxY<=w.getTopY() && w.getWorldBorder().contains(b)
            && w.isRegionLoaded(BlockPos.ofFloored(b.minX,b.minY,b.minZ),BlockPos.ofFloored(b.maxX,b.maxY,b.maxZ));
    }
    static boolean safe(ServerWorld w,BlockPos pos,BlockState s) {
        return !s.isAir() && !s.hasBlockEntity() && s.getFluidState().isEmpty()
            && s.getHardness(w,pos)>=0 && s.getBlock().getBlastResistance()<600
            && !s.isIn(DENY) && (!Rules.whitelist || s.isIn(ALLOW));
    }
    void crater(Vec3d at,int radius) {
        if (Rules.terrain && blasts.size()<4) blasts.add(new Sweep(at,at,radius));
    }
    void bore(Vec3d at,Vec3d next) {
        if (tunnel==null && Rules.terrain) tunnel=new Sweep(at,next,Rules.radius);
    }
    boolean busy(){return tunnel!=null || pending.size()>0;}
    boolean add(long packed) {
        if (totalQueued>=GLOBAL_CAP || pending.size()>=LOCAL_CAP || pending.offer(new DestructionQueue.BlockPos(BlockPos.unpackLongX(packed),BlockPos.unpackLongY(packed),BlockPos.unpackLongZ(packed)))!=DestructionQueue.Offer.ACCEPTED) return false;
        totalQueued++;
        return true;
    }
    int size(){return pending.size();}
    void cancelTunnel(){
        tunnel=null;
        if (tunnelBatch) {
            totalQueued-=pending.size();
            pending.clear();
            tunnelBatch=false;
        }
    }
    void clear(){
        totalQueued-=pending.size(); pending.clear(); blasts.clear(); tunnel=null;
    }
    /** True only for a successful tunnel edit, never a lightning crater. */
    boolean run(ServerPlayerEntity p, Budget global) {
        boolean excavated=false;
        if (!Rules.terrain || !p.canModifyBlocks()){clear();return false;}
        if (!global.available() || (!busy() && blasts.isEmpty())) return false;
        ServerWorld w=p.getServerWorld();
        long start=System.nanoTime(),limit=Math.min(global.nanos,Rules.micros*1000L);
        int scans=Math.min(4096,global.scans),edits=Math.min(Rules.edits,global.edits);
        dust=0;
        var access=new DestructionQueue.WorldAccess() {
            private BlockPos pos;
            private BlockState state;
            public boolean isChunkLoaded(DestructionQueue.BlockPos candidate) {
                pos=new BlockPos(candidate.x(),candidate.y(),candidate.z());
                return valid(w,pos);
            }
            public boolean mayDestroy(DestructionQueue.BlockPos ignored) {
                state=w.getBlockState(pos);
                return safe(w,pos,state) && w.canPlayerModifyAt(p,pos)
                    && PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(w,p,pos,state,null)
                    && w.getBlockState(pos)==state;
            }
            public boolean destroy(DestructionQueue.BlockPos ignored) {
                if (!w.setBlockState(pos,Blocks.AIR.getDefaultState(),Block.NOTIFY_ALL,16)) return false;
                PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(w,p,pos,state,null);
                if (dust++<2) w.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK,state),
                    pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,5,.45,.45,.45,.15);
                return true;
            }
        };
        while (scans>0 && edits>0 && System.nanoTime()-start<limit) {
            if (pending.size()>0) {
                var work=pending.tick(access,1,1);
                if (tunnelBatch && work.destroyed()>0) excavated=true;
                totalQueued-=work.inspected();
                scans-=work.inspected(); global.scans-=work.inspected();
                edits-=work.mutationAttempts(); global.edits-=work.mutationAttempts();
                continue;
            }
            Sweep job=tunnel!=null?tunnel:blasts.peek();
            if (job==null || totalQueued>=GLOBAL_CAP) break;
            tunnelBatch=job==tunnel;
            for(int n=0;n<64 && scans>0 && !job.done() && totalQueued<GLOBAL_CAP;n++) {
                scans--; global.scans--;
                if (job.contains(job.x+.5,job.y+.5,job.z+.5)) {
                    var pos=new BlockPos(job.x,job.y,job.z);
                    if (valid(w,pos) && safe(w,pos,w.getBlockState(pos))) add(pos.asLong());
                }
                job.advance();
            }
            if (job.done()) {
                if (job==tunnel) tunnel=null;
                else blasts.removeFirst();
            }
        }
        global.nanos-=System.nanoTime()-start;
        if (dust>0 && p.age%6==0) Storm.sound(p,"debris",.4f);
        return excavated;
    }
    private boolean valid(ServerWorld w,BlockPos pos) {
        return !w.isOutOfHeightLimit(pos) && w.getWorldBorder().contains(pos)
            && w.isChunkLoaded(pos) && w.isChunkLoaded(pos.north()) && w.isChunkLoaded(pos.south())
            && w.isChunkLoaded(pos.west()) && w.isChunkLoaded(pos.east());
    }
}
