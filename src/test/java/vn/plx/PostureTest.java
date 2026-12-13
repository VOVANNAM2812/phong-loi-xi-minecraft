package vn.plx;

import static org.junit.jupiter.api.Assertions.*;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.Test;

class PostureTest {
    @Test void tiltTracksSpeedAndAltitudeWithoutSnapping() {
        var pose=Posture.upright(0);
        for(int i=0;i<16;i++) pose=pose.step(new Vec3d(0,0,.78),0,false);
        assertEquals(34,pose.lean(),.3);
        for(int i=0;i<16;i++) pose=pose.step(new Vec3d(0,0,2.5),0,false);
        assertEquals(85,pose.lean(),.3);
        var uphill=pose.step(new Vec3d(0,1.5,2),0,false);
        var downhill=pose.step(new Vec3d(0,-1.5,2),0,false);
        assertTrue(uphill.lean()<pose.lean() && downhill.lean()>pose.lean());
        var slow=pose.step(Vec3d.ZERO,0,true);
        assertTrue(slow.lean()>0 && slow.lean()<pose.lean());
        for(int i=0;i<20;i++) slow=slow.step(Vec3d.ZERO,0,true);
        assertEquals(0,slow.lean());
        assertEquals(0,slow.roll());
    }
    @Test void turnDirectionAndWrap() {
        var pose=Posture.upright(0);
        assertTrue(pose.step(new Vec3d(-1,0,1),0,false).roll()<0);
        assertTrue(pose.step(new Vec3d(1,0,1),0,false).roll()>0);
        var wrap=Posture.upright(179).step(Vec3d.fromPolar(0,-179),0,false);
        assertTrue(Math.abs(wrap.roll())<4);
        assertEquals(-179,wrap.heading(),.01);
    }
}
