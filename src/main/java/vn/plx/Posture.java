package vn.plx;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Server-side root animation in degrees, shared by the owner and tracking clients. */
record Posture(float heading,float lean,float roll) {
    static Posture upright(float yaw) {return new Posture(yaw,0,0);}

    Posture step(Vec3d movement,float yaw,boolean hover) {
        float speed=hover?0:(float)movement.length();
        float horizontal=(float)movement.horizontalLength();
        boolean gliding=speed>.04f;
        float aim=gliding && horizontal>.04f?(float)Math.toDegrees(Math.atan2(-movement.x,movement.z)):yaw;
        float turn=MathHelper.wrapDegrees(aim-heading);
        float nextYaw=heading+Math.clamp(turn,-25,25);
        float dive=(float)Math.toDegrees(Math.atan2(-movement.y,horizontal));
        float forward=Math.min(1,speed/.78f);
        float fast=Math.clamp((speed-.78f)/1.72f,0,1);
        float pitch=gliding?Math.clamp(34*forward+51*fast+dive*(.35f*forward+.65f*fast),0,175):0;
        float bank=gliding?Math.clamp(-turn*4.5f,-32,32)*forward:0;
        return new Posture(MathHelper.wrapDegrees(nextYaw),approach(lean,pitch,.32f),approach(roll,bank,.34f));
    }
    private static float approach(float from,float to,float alpha) {
        return Math.abs(from-to)<.25f?to:MathHelper.lerp(alpha,from,to);
    }
}
