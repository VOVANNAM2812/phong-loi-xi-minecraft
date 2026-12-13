package vn.plx;

import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

/** Both rings are fixed in world space at cast time, perpendicular to the blink. */
final class BlinkRing {
    static final int LIFE=60;
    private static final double TAU=Math.PI*2;
    static final RenderLayer PLASMA=RenderLayer.getEntityTranslucent(Storm.id("textures/vortex.png"),false);
    static final RenderLayer GLOW=RenderLayer.getEntityTranslucentEmissive(Storm.id("textures/vortex.png"),false);
    private final Vec3d right,up,back,axis;
    private final double phase;
    private final Net.Flash fx;

    BlinkRing(Net.Flash fx) {
        this.fx=fx;
        axis=fx.end().subtract(fx.start()).normalize();
        Vec3d reference=Math.abs(axis.y)>.98?new Vec3d(1,0,0):new Vec3d(0,1,0);
        right=reference.crossProduct(axis).normalize();
        up=axis.crossProduct(right);
        back=fx.end().add(0,.56,0).subtract(axis.multiply(1.35));
        phase=(fx.seed()&1023)*TAU/1024;
    }
    void draw(MatrixStack m,VertexConsumer v,Vec3d eye,float age){
        if (age>=LIFE) return;
        int alpha=(int)(242*smooth((LIFE-age)/17));
        double swell=swell(age);
        double reach=Tuning.range*Tuning.range;
        if (age<7) Effects.arc(m,v,fx.start(),fx.end(),36,fx.seed(),.063f,(int)(218*(1-age/7)),false);
        if (eye.squaredDistanceTo(fx.start())<reach && back.squaredDistanceTo(fx.start())>4)
            corona(m,v,eye,fx.start(),age,1.78*swell,alpha);
        if (eye.squaredDistanceTo(back)<reach) corona(m,v,eye,back,age,1.29*swell,alpha);
    }
    private static double swell(float age) {
        return .28+.72*smooth((age+1)/6)+.045*Math.sin(age*.44)*Math.exp(-age*.08);
    }
    void drawPlasma(MatrixStack m,VertexConsumer v,Vec3d eye,float age,boolean glow) {
        if(age>=LIFE) return;
        double size=swell(age);
        if(back.squaredDistanceTo(fx.start())>4) plasma(m,v,eye,fx.start(),age,1.78*size,glow);
        plasma(m,v,eye,back,age,1.29*size,glow);
    }
    // Each band occupies one quadrant of the atlas, from its centre to radius 1.83.
    // The inner lip recedes along the travel axis. The moving crown curls toward the viewer.
    private static final double[] SPIN={-.072,.046,.030,.056};
    private static final double[] INNER={0,.22,.44,.49};
    private static final double[] OUTER={.71,1.20,1.53,1.77};
    private void plasma(MatrixStack m,VertexConsumer v,Vec3d eye,Vec3d center,float age,double size,boolean glow) {
        double d2=eye.squaredDistanceTo(center);
        if(d2<.16 || d2>=Tuning.range*Tuning.range) return;
        int segments=d2<144?48:d2<625?24:12;
        double fade=smooth((LIFE-age)/17)*smooth((Math.sqrt(d2)-.4)/.55);
        // Lift the light toward the eye to keep it in front of the depth-writing colour pass.
        if(glow) center=center.lerp(eye,.04/Math.sqrt(d2));
        MatrixStack.Entry mat=m.peek();
        for(int k=0;k<(d2<1024?4:3);k++) {
            double angle=phase+SPIN[k]*age;
            double scale=size*(1+.022*Math.sin(phase+k*1.6+age*.29));
            int alpha=(int)((glow?(k==0?250:214):142)*fade*(k==3?.75+.19*Math.sin(age*.36):1));
            if(alpha<1) continue;
            for(int i=0;i<segments;i++) {
                double a=TAU*i/segments,b=TAU*(i+1)/segments;
                vertex(mat,v,center,k,a,angle,INNER[k],scale,alpha);
                vertex(mat,v,center,k,a,angle,OUTER[k],scale,alpha);
                vertex(mat,v,center,k,b,angle,OUTER[k],scale,alpha);
                vertex(mat,v,center,k,b,angle,INNER[k],scale,alpha);
            }
        }
    }
    private void vertex(MatrixStack.Entry mat,VertexConsumer v,Vec3d c,int k,double a,double angle,
                        double r,double scale,int alpha) {
        double x=r*Math.cos(a+angle)*scale,y=r*Math.sin(a+angle)*scale;
        double z=scale*(.17-.10*r-.058*k+.041*r*Math.sin(5*a+angle*3));
        float u=(float)(.25+.5*(k%2)+r*Math.cos(a)/7.32);
        float t=(float)(.25+.5*(k/2)-r*Math.sin(a)/7.32);
        v.vertex(mat,(float)(c.x+right.x*x+up.x*y+axis.x*z),
                (float)(c.y+right.y*x+up.y*y+axis.y*z),(float)(c.z+right.z*x+up.z*y+axis.z*z))
            .color(255,255,255,alpha).texture(u,t).overlay(OverlayTexture.DEFAULT_UV)
            .light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(mat,(float)axis.x,(float)axis.y,(float)axis.z);
    }
    private static double smooth(double n){
        double t=Math.clamp(n,0,1);
        return t*t*(3-2*t);
    }
    private Vec3d point(Vec3d center,double angle,double r) {
        return center.add(right.multiply(Math.cos(angle)*r)).add(up.multiply(Math.sin(angle)*r));
    }
    private void corona(MatrixStack m,VertexConsumer v,Vec3d eye,Vec3d center,float age,double radius,int opacity) {
        double d2=eye.squaredDistanceTo(center);
        if (d2<.16) return;
        int segments=d2<144?64:d2<1024?40:24;
        double rotation=phase+.039*age;
        Vec3d prev=null;
        for(int i=0;i<=segments;i++) {
            double a=TAU*i/segments;
            double edge=1+.048*Math.sin(5*a+rotation)+.032*Math.cos(13*a-.21*age+phase)
                +.025*Math.sin(23*a+phase+.36*age);
            Vec3d next=point(center,a,radius*edge);
            if (prev!=null) {
                float width=(float)(.021+.009*Math.sin(a*4-.37*age));
                Effects.line(m,v,prev,next,width,opacity/2,false);
                if (d2<256) {
                    double da=TAU/segments;
                    double ri=radius*(.93+.067*Math.sin(8*a+age*.18)+.035*Math.sin(19*a-rotation));
                    double rj=radius*(.93+.067*Math.sin(8*(a-da)+age*.18)+.035*Math.sin(19*(a-da)-rotation));
                    Effects.line(m,v,point(center,a-da,rj),point(center,a,ri),.012f,opacity/2,i%12<4);
                }
            }
            prev=next;
        }
        if (d2>1024) return;
        // Chasing arcs, gold filaments and forked, irregular white-blue tips.
        int count=Tuning.branches+2;
        for(int j=0;j<count;j++){
            double a=rotation+TAU*j/count;
            boolean gold=j%3==1;
            double r=gold?.87:1.105;
            Vec3d start=point(center,a,radius);
            Vec3d tip=point(center,a+.33,radius*(r+.06*Math.sin(age*.26+j)));
            Effects.arc(m,v,start,tip,6,fx.seed()+j,.019f,opacity,gold);
            if (d2>256) continue;
            Vec3d spark=point(center,a+.6,radius*(1.2+.12*Math.sin(j+age*.13)));
            int seed=fx.seed()+j*739+(int)age/4;
            Effects.arc(m,v,tip,spark,7,seed,.014f,opacity*4/5,gold);
            Effects.arc(m,v,tip,point(center,a+.73,radius*.79),6,seed+73,.012f,opacity*2/3,false);
        }
    }
}
