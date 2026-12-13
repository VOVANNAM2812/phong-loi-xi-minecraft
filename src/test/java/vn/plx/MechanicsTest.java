package vn.plx;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.Test;
import static vn.plx.Controls.*;

class MechanicsTest {
    @Test void arenaRegression(){ vn.phongloixi.core.DestructionQueueTest.main(new String[0]); }
    @Test void cooldownAndPersistence() {
        var v=Reserve.FULL.spend(BLINK,false);
        assertEquals(2382,v.energy());
        assertEquals(v,Reserve.restore(v.save()));
        for (int i=0;i<4;i++){
            assertNull(v.spend(BLINK,true));
            v=v.tick(false);
        }
        assertEquals(2364,v.spend(BLINK,false).energy());
        assertEquals(new Reserve(0,4,0,120),Reserve.restore(List.of(-1,450,-2,900)));
    }
    @Test void migrateAndRecharge() {
        assertEquals(Reserve.FULL,Reserve.restore(List.of(100,0,0,0)));
        var half=Reserve.restore(List.of(50,26,4,9));
        assertEquals(new Reserve(1200,4,4,9),half);
        for(int i=0;i<600;i++) half=half.tick(true);
        assertEquals(Reserve.FULL,half.tick(true));
        var low=new Reserve(81,0,0,0);
        assertEquals(low,Reserve.restore(low.save()));
    }
    @Test void drillingCostsFourTimesBoost(){
        var v=Reserve.FULL;
        for(int i=0;i<600;i++) v=v.spend(BOOST,false).spend(DIG,false);
        assertEquals(0,v.energy());
        assertNull(new Reserve(2,0,0,0).spend(DIG,false));
        assertEquals(v,v.spend(DIG,true));
    }
    @Test void finitePower() {
        var v=Reserve.FULL;
        for(int i=0;i<2400;i++) v=v.spend(BOOST,false);
        assertNull(v.spend(BOOST,false));
        assertNull(v.spend(CHARGE,false));
        assertNotNull(v.spend(CHARGE,true));
        assertNull(v.spend(12345,true));
    }
    @Test void boostStaysHeldBetweenBlinkPresses() {
        var keys=new Controls();
        assertTrue(keys.accept(BOOST|FORWARD,10));
        assertTrue(keys.accept(BOOST|FORWARD|BLINK,11));
        assertTrue(keys.accept(BOOST|FORWARD,11));
        assertEquals(BOOST|FORWARD|BLINK,keys.sample(11));
        assertEquals(BOOST|FORWARD,keys.sample(12));
        assertTrue(keys.accept(BOOST|FORWARD|BLINK,15));
        assertEquals(BOOST|FORWARD|BLINK,keys.sample(15));
    }
    @Test void malformedPacketsFloodAndStaleInput() {
        var c=new Controls();
        assertFalse(c.accept(1<<13,0));
        assertFalse(c.accept(-1,0));
        assertFalse(c.accept(FORWARD|BACK,0));
        assertTrue(c.accept(OPEN|FORWARD,1));
        assertTrue(c.accept(BLINK|FORWARD,1));
        assertTrue(c.accept(BLINK|FORWARD,1));
        assertFalse(c.accept(DIG,1));
        assertEquals(OPEN|BLINK|FORWARD,c.sample(1));
        assertEquals(FORWARD,c.sample(2));
        assertEquals(0,c.sample(8));
    }
    @Test void sweepCoversDiagonalAndCaps() {
        var s=new Quarry.Sweep(Vec3d.ZERO,new Vec3d(12,0,12),4);
        assertTrue(s.contains(6,3.99,6));
        assertFalse(s.contains(6,4.01,6));
        assertTrue(s.contains(-2,0,-2));
        assertFalse(s.contains(16,0,16));
        int count=0;
        while (!s.done()){count++;s.advance();}
        assertEquals(21*9*21,count);
    }
    @Test void dedupAndBackpressure() {
        Quarry[] all={new Quarry(),new Quarry(),new Quarry(),new Quarry(),new Quarry()};
        try {
            for(int j=0;j<4;j++) {
                var q=all[j];
                for(int i=0;i<8192;i++) assertTrue(q.add(i));
                assertFalse(q.add(9000));
            }
            assertFalse(all[4].add(1));
            all[0].clear();
            assertTrue(all[4].add(1));
            assertFalse(all[4].add(1));
            assertEquals(1,all[4].size());
            assertFalse(new Quarry.Budget(1,1,0).available());
            assertFalse(new Quarry.Budget(0,1,10000).available());
        } finally {for(var q:all) q.clear();}
    }
}
