package vn.plx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.*;
import static net.minecraft.util.math.RotationAxis.*;

/** Editable rig in blocks. Positive y points down inside the player model. */
final class Plumage extends FeatureRenderer<AbstractClientPlayerEntity,PlayerEntityModel<AbstractClientPlayerEntity>> {
    static final RenderLayer FEATHERS=RenderLayer.getEntityCutoutNoCull(Storm.id("textures/wing.png"));
    static final RenderLayer VEINS=RenderLayer.getEntityCutoutNoCull(Storm.id("textures/veins.png"));
    static final int SUN=LightmapTextureManager.MAX_LIGHT_COORDINATE;
    Plumage(PlayerEntityRenderer parent){super(parent);}

    public void render(MatrixStack m, VertexConsumerProvider out,int light,AbstractClientPlayerEntity p,
                       float stride,float speed,float partial,float time,float yaw,float pitch) {
        var a=Wings.states.get(p.getId());
        if (a==null || p.isInvisible() || p.isSpectator()) return;
        float d=p.distanceTo(MinecraftClient.getInstance().gameRenderer.getCamera().getFocusedEntity());
        if (d>Tuning.range) return;
        float u=MathHelper.lerp(partial,a.prev,a.open);
        u=u*u*(3-2*u);
        if (u<.01) return;
        m.push();
        getContextModel().body.rotate(m);
        m.translate(0,.18,.17);
        float tuck=Math.min(1,a.sample(partial).lean()/85f);
        for(int layer=0;layer<(d<38?2:1);layer++) {
            var vertices=out.getBuffer(layer==0?FEATHERS:VEINS);
            for(int side:new int[]{-1,1}) {
                m.push();
                m.scale(side,1,1);
                m.translate(.119,0,0);
                m.scale(u,.4f+.6f*u,u);
                float beat=MathHelper.sin(time*.16f)*(1-a.sweep*.85f)*(1-.5f*a.hover);
                m.multiply(POSITIVE_Y.rotationDegrees(-10-17*a.sweep-52*(1-u)));
                m.multiply(POSITIVE_Z.rotationDegrees(57*(1-u)-6+59*tuck-10*a.hover-8*a.cast+beat*6));
                int lum=layer==1?SUN:Math.max(0x90,light&255)|(light&0xffff0000);
                // Root coverts, then elbow and swept outer primaries.
                for(int i=0;i<6;i++) plume(m,vertices,lum,3,0,0,.044f-i*.011f,
                    .62f-i*.038f,.102f,-36+i*15,2);
                m.translate(.35,-.024,.02);
                m.multiply(POSITIVE_Z.rotationDegrees(7+beat*3-11*a.cast));
                for(int i=0;i<10;i++) plume(m,vertices,lum,2,0,0,.021f-i*.009f,
                    1.12f-i*.049f,.125f,-27+i*8,3);
                m.translate(.37,-.02,.015);
                m.multiply(POSITIVE_Z.rotationDegrees(-8+MathHelper.sin(time*.19f-.9f)*5));
                int step=d>48?2:1;
                for(int i=0;i<14;i+=step) {
                    float delay=MathHelper.sin(time*.19f-1.2f-i*.12f)*2;
                    float arc=-32+i*5.25f+delay+9*a.sweep;
                    plume(m,vertices,lum,i%3==0?1:0,0,0,-.02f-i*.01f,
                        1.87f-i*.084f,.113f*step,arc,d>48?2:5);
                    if (d<48) plume(m,vertices,lum,1,-.13f,0,.05f-i*.006f,
                        1.40f-i*.065f,.105f,arc+2,4);
                }
                m.pop();
            }
        }
        if (d<36) {
            var v=out.getBuffer(RenderLayer.getLightning());
            for(int sign:new int[]{-1,1}){
                m.push();m.scale(sign,1,1);
                m.translate(.12,0,.12);
                m.multiply(POSITIVE_Y.rotationDegrees(-10-17*a.sweep-52*(1-u)));
                m.multiply(POSITIVE_Z.rotationDegrees(57*(1-u)-6+59*tuck-10*a.hover-8*a.cast+MathHelper.sin(time*.19f)*5));
                m.scale(u,u,u);
                for(int i=0;i<Tuning.branches;i++) {
                    float f=i/(float)Tuning.branches;
                    Effects.arc(m,v,new Vec3d(.03,0,0),new Vec3d(2.06-f,-.83+1.36*f,0),
                        13,(int)time/3+31*i+sign*43,.013f,190,true);
                }
                m.pop();
            }
        }
        m.pop();
    }

    // Curved vanes meet at a raised shaft. A second skin closes the back.
    static void plume(MatrixStack m,VertexConsumer v,int light,int row,float x,float y,float z,
                      float len,float width,float angle,int steps){
        m.push();m.translate(x,y,z);m.multiply(POSITIVE_Z.rotationDegrees(angle));
        var mat=m.peek();
        for(int j=0;j<steps;j++){
            float a=(float)j/steps,b=(float)(j+1)/steps;
            for(int face=-1;face<=1;face+=2) for(int h=-1;h<=1;h+=2) {
                point(mat,v,light,row,len,width,a,0,face);
                point(mat,v,light,row,len,width,a,h,face);
                point(mat,v,light,row,len,width,b,h,face);
                point(mat,v,light,row,len,width,b,0,face);
            }
        }
        m.pop();
    }
    static void point(MatrixStack.Entry mat,VertexConsumer v,int light,int row,float len,float width,float u,int h,int face){
        float taper=(1-u)*(.61f+2.1f*u);
        float bend=len*(.17f*u-.24f*u*u);
        v.vertex(mat,len*u,bend+width*h*taper,((h==0?width*.24f*taper:0)*face+(light==SUN?.0016f*face:0))-u*u*.08f)
            .color(0xffffffff).texture(.002f+.996f*u,(row+.5f+h*.49f)*.25f)
            .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(mat,0,.2f*h,face);
    }
}
