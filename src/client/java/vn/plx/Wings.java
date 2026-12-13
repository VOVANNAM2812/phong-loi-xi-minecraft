package vn.plx;

import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.*;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.math.*;
import org.lwjgl.glfw.GLFW;
import static vn.plx.Controls.*;

public final class Wings implements ClientModInitializer {
    static final Map<Integer,Animation> states=new HashMap<>();
    static final KeyBinding[] keys=new KeyBinding[9];
    public static int clock;
    public static double shake(){return impulse*Tuning.shake;}
    static float impulse;
    private int last;
    static final class Animation {
        Net.Pose pose;
        float prev,open,sweep,cast,hover;
        Posture from,to;
        Posture sample(float partial){
            float t=Math.clamp(partial,0,1);
            return new Posture(MathHelper.lerpAngleDegrees(t,from.heading(),to.heading()),
                MathHelper.lerp(t,from.lean(),to.lean()),MathHelper.lerp(t,from.roll(),to.roll()));
        }
        int age;
        final Deque<Vec3d> trail=new ArrayDeque<>();
        void update(AbstractClientPlayerEntity p) {
            age++;
            prev=open;
            open=Math.clamp(open+(pose.has(Net.ACTIVE)?1f/12:-1f/8),0,1);
            sweep+=((pose.has(Net.FAST)?1f:(float)Math.min(.36,pose.motion().length()*.46))-sweep)*.27f;
            cast+=((pose.has(Net.CAST)?1:0)-cast)*.34f;
            hover+=((pose.has(Net.STILL)?1:0)-hover)*.22f;
            from=to;
            to=pose.has(Net.ACTIVE)?pose.body():Posture.upright(p.getYaw());
            if (pose.has(Net.FAST)) {
                if (!trail.isEmpty() && trail.peekFirst().squaredDistanceTo(p.getPos())>100) trail.clear();
                trail.addFirst(p.getPos());
            } else if (!trail.isEmpty()) trail.removeLast();
            if (trail.size()>Tuning.length) trail.removeLast();
        }
    }
    public void onInitializeClient(){
        Tuning.read();
        String[] names={"open","hover","boost","blink","shot","charge","dig","options","boost_blink"};
        int[] defaults={GLFW.GLFW_KEY_V,GLFW.GLFW_KEY_H,GLFW.GLFW_KEY_LEFT_ALT,GLFW.GLFW_KEY_R,
            GLFW.GLFW_KEY_G,GLFW.GLFW_KEY_C,GLFW.GLFW_KEY_B,GLFW.GLFW_KEY_K,GLFW.GLFW_KEY_J};
        for(int i=0;i<keys.length;i++) keys[i]=KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.phongloixi."+names[i],InputUtil.Type.KEYSYM,defaults[i],"key.categories.phongloixi"));
        ClientPlayNetworking.registerGlobalReceiver(Net.Pose.ID,(pose,ctx)->{
            var a=states.computeIfAbsent(pose.player(),id->new Animation());
            a.age=0;a.pose=pose;
            if (a.from==null) a.from=a.to=pose.body();
            var p=ctx.player();
            if (pose.player()==p.getId()) {
                if (pose.has(Net.BLINKED)) FlightCamera.pulse();
                if (pose.has(Net.ACTIVE)) p.setAttached(Storm.TARGET,pose.at());
                else p.removeAttached(Storm.TARGET);
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.Flash.ID,(fx,ctx)->{
            Effects.add(fx);
            double d=ctx.player().getPos().distanceTo(fx.start());
            float force=switch(fx.type()){
                case Net.Flash.THUNDER->2.8f;
                case Net.Flash.RIFT,Net.Flash.IMPACT->1.4f;
                default->0;
            };
            impulse=Math.max(impulse,force*(float)Math.max(0,1-d/48));
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler,c)->reset());
        ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register((c,w)->{
            reset();
            if (c.player!=null) c.player.removeAttached(Storm.TARGET);
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type,renderer,helper,ctx)->{
            if (renderer instanceof PlayerEntityRenderer r) helper.register(new Plumage(r));
        });
        WorldRenderEvents.AFTER_ENTITIES.register(Effects::render);
        HudRenderCallback.EVENT.register((g,counter)->{
            var c=MinecraftClient.getInstance();
            if (c.player==null || c.options.hudHidden) return;
            var a=states.get(c.player.getId());
            if (a==null || !a.pose.has(Net.ACTIVE)) return;
            var v=a.pose;
            int x=10,y=g.getScaledWindowHeight()-43;
            g.fill(x-3,y-4,x+107,y+31,0xb5091723);
            String meter=v.energy()+" / "+Reserve.MAX;
            g.drawTextWithShadow(c.textRenderer,meter,x+100-c.textRenderer.getWidth(meter),y+19,0xff8fefff);
            g.fill(x,y+11,x+100,y+14,0xff284859);
            g.fill(x,y+11,x+Math.clamp((v.energy()*100+Reserve.MAX-1)/Reserve.MAX,0,100),y+14,0xff52f6fa);
            g.fill(x,y+15,x+v.charge()*100/30,y+17,0xffffcb61);
            g.drawTextWithShadow(c.textRenderer,Text.translatable(v.has(Net.STILL)?"plx.hold":
                v.has(Net.FAST)?"plx.fast":"plx.fly"),x,y,0xffdfffff);
            if (v.has(Net.DRILL)) g.drawTextWithShadow(c.textRenderer,Text.translatable("plx.dig"),x+55,y,0xffffb440);
        });
    }
    void reset(){FlightCamera.reset();states.clear();Effects.events.clear();last=0;impulse=0;}
    private void tick(MinecraftClient c){
        if (c.player==null || c.world==null || c.isPaused()) return;
        clock++;impulse*=.76f;
        states.entrySet().removeIf(e->{
            var a=e.getValue();
            if (c.world.getEntityById(e.getKey()) instanceof AbstractClientPlayerEntity player) a.update(player);
            else a.age++;
            if (a.age>60 && c.player.getId()==e.getKey()) c.player.removeAttached(Storm.TARGET);
            return a.age>60 || (!a.pose.has(Net.ACTIVE) && a.open==0);
        });
        var local=states.get(c.player.getId());
        FlightCamera.tick(local!=null && local.pose.has(Net.FAST));
        Effects.events.removeIf(e->e.dead());
        if (!ClientPlayNetworking.canSend(Net.Intent.ID)) return;
        int bits=0;
        if (c.currentScreen==null) {
            if (keys[7].wasPressed()) c.setScreen(new Tuning());
            for(int i=0;i<7;i++) {
                if ((i==2 || i==5)?keys[i].isPressed():keys[i].wasPressed()) bits|=1<<i;
            }
            // Consume the alternate press even with boost up. Never queue a delayed jump.
            if (keys[8].wasPressed() && (bits&BOOST)!=0) bits|=BLINK;
            if (c.player.hasAttached(Storm.TARGET)) {
                var o=c.options;
                bits|=axisKeys(o.forwardKey,o.backKey,FORWARD,BACK)
                    |axisKeys(o.leftKey,o.rightKey,LEFT,RIGHT)|axisKeys(o.jumpKey,o.sneakKey,UP,DOWN);
            }
        }
        if (bits!=last || (bits&EDGES)!=0 || (bits!=0 && clock%3==0))
            ClientPlayNetworking.send(new Net.Intent(bits));
        last=bits;
    }
    int axisKeys(KeyBinding a,KeyBinding b,int left,int right) {
        return a.isPressed()==b.isPressed()?0:a.isPressed()?left:right;
    }
}
