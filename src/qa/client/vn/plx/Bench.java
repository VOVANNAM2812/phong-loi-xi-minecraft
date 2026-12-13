package vn.plx;

import java.lang.management.ManagementFactory;
import java.util.*;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import static vn.plx.Controls.*;

/** Wall clock scenarios in the throwaway Showcase world. */
final class Bench {
    private final String[] names={"warmup","idle","flight","tunnel","aoe","newChunks"};
    private final List<Double> ms=new ArrayList<>();
    private long start,prev,gcStart;
    private int phase,step,ticks;
    private int lane;
    private double highHeap;
    private long gc() {
        return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(b->Math.max(0,b.getCollectionTime())).sum();
    }
    void frame() {
        long now=System.nanoTime();
        if (prev>0) ms.add((now-prev)/1e6);
        prev=now;
    }
    void tick(MinecraftClient c) {
        var server=c.getServer();
        long now=System.nanoTime();
        if (start==0) {
            start=prev=now; ms.clear();ticks=server.getTicks();gcStart=gc();
            c.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            System.out.println("PLX PERF screen="+c.getWindow().getFramebufferWidth()+"x"+c.getWindow().getFramebufferHeight());
        }
        if (phase>=names.length) return;
        double seconds=(now-start)*1e-9;
        if (seconds>=(phase==0?120:60)) {
            Collections.sort(ms);
            if (!ms.isEmpty()) {
                int n=ms.size();
                double slow=ms.subList((int)(n*.99),n).stream().mapToDouble(v->v).average().orElseThrow();
                System.out.printf(Locale.ROOT,"PLX PERF %s seconds=%.2f frames=%d fps=%.2f low1=%.2f p95=%.2f p99=%.2f tps=%.2f msptLast100=%.2f peakHeapMiB=%.0f gcMs=%d lanes=%d pos=%s%n",
                    names[phase],seconds,n,n/seconds,1000/slow,ms.get((int)(n*.95)),ms.get((int)(n*.99)),
                    (server.getTicks()-ticks)/seconds,server.getAverageNanosPerTick()/1e6,highHeap,gc()-gcStart,lane,c.player.getPos());
            }
            phase++;step=0;start=prev=0;highHeap=0;
            if (phase==names.length) c.scheduleStop();
            return;
        }
        var runtime=Runtime.getRuntime();
        highHeap=Math.max(highHeap,(runtime.totalMemory()-runtime.freeMemory())/1048576.);
        int bits=0;
        step++;
        c.player.setYaw(0);
        c.player.setPitch(0);
        if (phase==0) {
            if(step==12) bits=OPEN;
            if(step==40) move(c,0,-40,0);
            if(step>=70 && step<70+1760) {
                int i=step-70;
                server.execute(()->{
                    var w=server.getOverworld();
                    int z=i%160-80, y=-56+i/160;
                    for(int x=-88;x<=88;x++) {
                        BlockPos pos=new BlockPos(x,y,z);
                        if(w.isChunkLoaded(pos)) w.setBlockState(pos,Blocks.STONE.getDefaultState(),2);
                    }
                });
            }
        } else if (phase==2) {
            c.player.setYaw(step*1.35f);
            bits=FORWARD;
        } else if (phase==3) {
            if(step==1) {bits=DIG;move(c,-82,-52,-85);}
            else if (step>5 && c.player.getZ()>84 && lane<16) {
                lane++;move(c,-82+lane*10,-52,-85);
            } else if(step>5) bits=BOOST|FORWARD;
        } else if (phase==4) {
            if(step==1) {bits=DIG;move(c,0,-40,-30);}
            c.player.setPitch(60);c.player.setYaw(step*.35f);bits|=CHARGE;
        } else if (phase==5) {
            if (step==1) move(c,0,-36,0);
            if (step>6) bits=FORWARD|BOOST;
        }
        ClientPlayNetworking.send(new Net.Intent(bits));
    }
    private void move(MinecraftClient c,int x,int y,int z) {
        var s=c.getServer();
        s.execute(()->s.getPlayerManager().getPlayerList().getFirst().teleport(s.getOverworld(),x+.5,y,z+.5,0,0));
    }
}
