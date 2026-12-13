package vn.plx;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.test.*;
import net.minecraft.util.math.*;

public class TunnelTest implements FabricGameTest {
    @GameTest(templateName=FabricGameTest.EMPTY_STRUCTURE,tickLimit=160)
    public void mountain(TestContext ctx) {
        var w=ctx.getWorld();
        var p=ctx.createMockCreativeServerPlayerInWorld();
        var origin=ctx.getAbsolutePos(new BlockPos(2,14,2));
        var a=origin.toCenterPos();
        p.setPosition(a);
        var q=new Quarry();
        for(int i=-3;i<=3;i++) for(int j=-3;j<=3;j++) for(int k=2;k<=7;k++)
            w.setBlockState(origin.add(i,j,k),Blocks.STONE.getDefaultState());
        w.setBlockState(origin.add(2,0,4),Blocks.CHEST.getDefaultState());
        w.setBlockState(origin.add(-2,0,4),Blocks.BEDROCK.getDefaultState());
        w.setBlockState(origin.add(1,2,4),Blocks.WATER.getDefaultState());
        var dir=new Vec3d(0,0,1);
        var blocked=Flight.blink(w,p.getBoundingBox(),a,dir);
        ctx.assertTrue(blocked.distanceTo(a)<2,"blink crossed stone");
        q.bore(a,a.add(0,0,7));
        ctx.assertTrue(!q.run(p,new Quarry.Budget(8192,100,0)),"charged while budget was empty");
        ctx.assertTrue(q.busy(),"deadline ignored");
        boolean[] charged={q.run(p,new Quarry.Budget(4096,1,100000000))};
        ctx.assertTrue(q.busy(),"no backpressure");
        for(int i=1;i<=90;i++) ctx.runAtTick(i,()->charged[0]|=q.run(p,new Quarry.Budget(4096,64,4000000)));
        ctx.runAtTick(91,()->{
            ctx.assertTrue(charged[0],"tunnel removed stone without surcharge");
            ctx.assertTrue(!q.busy(),"queue stalled");
            for(int k=2;k<=7;k++) for(int x=-3;x<=3;x++)
                ctx.assertTrue(w.getBlockState(origin.add(x,-1,k)).getCollisionShape(w,origin.add(x,-1,k)).isEmpty(),"incomplete tunnel "+x+","+k+" "+w.getBlockState(origin.add(x,-1,k)));
            ctx.assertTrue(w.getBlockState(origin.add(2,0,4)).isOf(Blocks.CHEST),"chest");
            ctx.assertTrue(w.getBlockState(origin.add(-2,0,4)).isOf(Blocks.BEDROCK),"bedrock");
            ctx.assertTrue(w.getBlockState(origin.add(1,2,4)).isOf(Blocks.WATER),"water");
            w.setBlockState(origin,Blocks.STONE.getDefaultState());
            q.crater(a,1);
            q.bore(a.add(0,10,0),a.add(0,10,1)); // Empty tunnel alongside a real lightning edit.
        });
        for(int i=92;i<100;i++) ctx.runAtTick(i,()->{
            ctx.assertTrue(!q.run(p,new Quarry.Budget(4096,64,4000000)),"charged tunnel fee for lightning");
        });
        ctx.runAtTick(100,()->{
            ctx.assertTrue(!w.getBlockState(origin).isOf(Blocks.STONE),"crater never excavated");
            ctx.complete();
        });
    }
}
