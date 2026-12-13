package vn.plx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.MathHelper;

/** The local server-confirmed pose drives the lens. Never move the player's eyes or aim. */
public final class FlightCamera {
    private static float previous,amount,boost,blink;
    private static int hold;
    private FlightCamera() {}

    static void reset() {
        previous=amount=boost=blink=0;
        hold=0;
    }
    static void pulse(){hold=4;}
    static void tick(boolean fast) {
        previous=amount;
        boost=Math.clamp(boost+(fast?1f/6:-1f/10),0,1);
        blink=Math.clamp(blink+(hold>0?1f/3:-1f/15),0,1);
        if(hold>0) hold--;
        float cruise=.70f*smooth(boost);
        amount=cruise+(1-cruise)*smooth(blink);
    }
    private static float smooth(float x){return x*x*(3-2*x);}
    private static float weight(float delta) {
        var client=MinecraftClient.getInstance();
        if(client.player==null || client.getCameraEntity()!=client.player || client.player.isUsingSpyglass()
                || !client.player.isAlive() || client.player.isSpectator()) return 0;
        return MathHelper.lerp(Math.clamp(delta,0,1),previous,amount)*(float)Tuning.zoom;
    }
    public static float distance(Camera camera,float base) {
        return base+2.6f*weight(camera.getLastTickDelta());
    }
    public static double fieldOfView(float delta,double base) {
        double extra=18*weight(delta);
        return base+Math.min(extra,Math.max(0,120-base));
    }
}
