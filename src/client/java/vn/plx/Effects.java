package vn.plx;

import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import static vn.plx.Net.Flash.*;

final class Effects {
    static final Deque<Effect> events=new ArrayDeque<>();
    record Effect(Net.Flash fx,int born,int life,BlinkRing ring){
        boolean dead(){return Wings.clock-born>=life;}
    }
    static void add(Net.Flash fx){
        if (fx.type()==CANCEL) {
            events.removeIf(e->e.fx.type()==WARN && e.fx.start().equals(fx.start()));
            return;
        }
        if (events.size()>=Tuning.bursts) events.removeFirst();
        events.add(new Effect(fx,Wings.clock,switch(fx.type()){
            case WARN->30; case RIFT->BlinkRing.LIFE;case THUNDER->12;case IMPACT->8;default->4;
        },fx.type()==RIFT?new BlinkRing(fx):null));
    }
    static void render(WorldRenderContext c){
        MatrixStack m=c.matrixStack();
        if (m==null || c.consumers()==null) return;
        Vec3d eye=c.camera().getPos();
        var v=c.consumers().getBuffer(RenderLayer.getLightning());
        m.push();m.translate(-eye.x,-eye.y,-eye.z);
        int ribbons=0;
        for(var a:Wings.states.values()){
            if (a.trail.size()<2 || eye.squaredDistanceTo(a.pose.at())>4096 || ribbons>=32) continue;
            for(int h=-1;h<=1;h++) {
                ribbons++;
                Vec3d last=null;
                int j=0;
                for(var pos:a.trail){
                    var step=a.pose.motion();
                    Vec3d offset=new Vec3d(-step.z,0,step.x).normalize().multiply(.43*h);
                    var point=pos.add(offset).add(0,1.11+.10*Math.sin(j+h),0);
                    float fade=1-j/(float)Tuning.length;
                    if (last!=null) arc(m,v,last,point,3,j+17*h,.059f*fade,(int)(220*fade),false);
                    j++;last=point;
                }
            }
        }
        for(var event:events){
            var f=event.fx(); Vec3d p=f.start();
            if (event.ring()!=null) {
                event.ring().draw(m,v,eye,Wings.clock-event.born()+c.tickCounter().getTickDelta(false));
                continue;
            }
            if (eye.squaredDistanceTo(p)>Tuning.range*Tuning.range) continue;
            float t=(Wings.clock-event.born()+c.tickCounter().getTickDelta(false))/event.life();
            int alpha=(int)(225*Math.max(0,1-t));
            switch(f.type()){
                case ARC -> arc(m,v,p,f.end(),12,f.seed(),.062f,alpha,false);
                case WARN -> ring(m,v,p.add(0,.17,0),9,90+(int)(t*145),f.seed());
                default -> {
                    boolean storm=f.type()==THUNDER;
                    int branches=storm?Tuning.branches*2:3;
                    ring(m,v,p.add(0,.15,0),(storm?11:3)*Math.sqrt(Math.max(0,t)),alpha,f.seed());
                    for(int i=0;i<branches;i++){
                        double a=i*6.283/branches;
                        Vec3d target=p.add(Math.sin(a)*(storm?5:1),0,Math.cos(a)*(storm?5:1));
                        arc(m,v,p.add(0,storm?20:4,0),target,22,f.seed()+i,.115f,alpha,false);
                    }
                }
            }
        }
        // Switching layers may finish the lightning buffer. Submit all plasma together.
        for(int pass=0;pass<2;pass++) {
            VertexConsumer plasma=null;
            for(var e:events) if(e.ring()!=null) {
                if(plasma==null) plasma=c.consumers().getBuffer(pass==0?BlinkRing.PLASMA:BlinkRing.GLOW);
                e.ring().drawPlasma(m,plasma,eye,Wings.clock-e.born()+c.tickCounter().getTickDelta(false),pass==1);
            }
        }
        m.pop();
    }
    static void ring(MatrixStack m,VertexConsumer v,Vec3d p,double radius,int alpha,int seed){
        Vec3d prev=p.add(radius,0,0);
        for(int i=1;i<=40;i++){
            double t=i*Math.PI/20,r=radius*(1+.055*Math.sin(7*t));
            double a=Math.cos(t)*r,b=Math.sin(t)*r;
            Vec3d next=p.add(a,0,b);
            arc(m,v,prev,next,2,seed+i,.048f,alpha,false);
            prev=next;
        }
    }
    static void arc(MatrixStack m,VertexConsumer v,Vec3d a,Vec3d b,int steps,int seed,float width,int alpha,boolean gold) {
        var rand=new Random(seed);
        Vec3d d=b.subtract(a);
        double noise=Math.min(steps==3?.14:.83,d.length()/steps*.46);
        Vec3d prev=a;
        for(int i=1;i<=steps;i++) {
            Vec3d to=i==steps?b:a.add(d.multiply((double)i/steps))
                .add(rand.nextGaussian()*noise,rand.nextGaussian()*noise,rand.nextGaussian()*noise);
            line(m,v,prev,to,width,alpha,gold && i<steps*.48);
            if (steps>=10 && i%5==0) {
                var fork=to.add(d.multiply(.1)).add(0,noise*3,noise);
                line(m,v,to,fork,width*.55f,alpha/2,gold);
            }
            prev=to;
        }
    }
    static void line(MatrixStack m,VertexConsumer v,Vec3d a,Vec3d b,float width,int alpha,boolean gold) {
        for(int layer=0;layer<2;layer++) {
            float w=layer==0?width:width*.34f;
            int col=(layer==0?(gold?0xffa834:0x1abcff):0xefffff)|((layer==0?alpha/3:alpha)<<24);
            for(int axis=0;axis<3;axis++){
                float x=axis==0?w:0,y=axis==1?w:0,z=axis==2?w:0;
                var mat=m.peek().getPositionMatrix();
                v.vertex(mat,(float)a.x-x,(float)a.y-y,(float)a.z-z).color(col);
                v.vertex(mat,(float)a.x+x,(float)a.y+y,(float)a.z+z).color(col);
                v.vertex(mat,(float)b.x+x,(float)b.y+y,(float)b.z+z).color(col);
                v.vertex(mat,(float)b.x-x,(float)b.y-y,(float)b.z-z).color(col);
            }
        }
    }
}
