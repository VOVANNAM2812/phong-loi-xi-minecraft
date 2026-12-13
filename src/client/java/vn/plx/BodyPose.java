package vn.plx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import static net.minecraft.util.math.RotationAxis.*;

public final class BodyPose {
    private static Wings.Animation animation(LivingEntity p) {
        var c=MinecraftClient.getInstance();
        if (p.isSleeping() || !p.isAlive() || p.hasVehicle() || p.isFallFlying()
            || (p==c.player && c.options.getPerspective().isFirstPerson())) return null;
        return Wings.states.get(p.getId());
    }
    public static void rotate(LivingEntity p,MatrixStack m,float yaw,float partial) {
        var a=animation(p);
        if (a==null) return;
        Posture pose=a.sample(partial);
        // Rotate the whole render tree about the waist. Armour, held items and wings inherit it.
        m.translate(0,.91,0);
        m.multiply(POSITIVE_Y.rotationDegrees(MathHelper.wrapDegrees(yaw-pose.heading())));
        // Bank around forward before pitching the player horizontal.
        m.multiply(POSITIVE_Z.rotationDegrees(pose.roll()));
        m.multiply(POSITIVE_X.rotationDegrees(-pose.lean()));
        m.translate(0,-.91,0);
    }
    public static void limbs(LivingEntity p,PlayerEntityModel<?> model,float partial) {
        var a=animation(p);
        if (a==null) return;
        Posture pose=a.sample(partial);
        float flight=Math.clamp(pose.lean()/80f,0,1);
        float weight=a.open;
        model.body.pitch*=1-weight;
        model.head.pitch=MathHelper.lerp(weight,model.head.pitch,
            (float)Math.toRadians(Math.clamp(p.getPitch()-pose.lean(),-83,55)));
        model.head.yaw=MathHelper.lerp(weight,model.head.yaw,(float)Math.toRadians(
            Math.clamp(MathHelper.wrapDegrees(p.getYaw()-pose.heading()),-48,48))*(1-.85f*flight));
        model.hat.copyTransform(model.head);
        model.jacket.copyTransform(model.body);
        for(int side:new int[]{-1,1}) {
            var leg=side<0?model.rightLeg:model.leftLeg;
            var arm=side<0?model.rightArm:model.leftArm;
            leg.pitch=MathHelper.lerp(weight,leg.pitch,(1-flight)*(.07f+side*.12f));
            leg.yaw*=1-weight;
            leg.roll=MathHelper.lerp(weight,leg.roll,-side*.045f);
            if (!p.isUsingItem()) {
                arm.pitch=MathHelper.lerp(weight,arm.pitch,.11f+.26f*flight-(side<0?1.44f:0)*a.cast);
                arm.roll=MathHelper.lerp(weight,arm.roll,-side*(.24f+.08f*flight));
                arm.yaw*=1-weight;
            }
        }
        model.rightSleeve.copyTransform(model.rightArm);
        model.leftSleeve.copyTransform(model.leftArm);
        model.rightPants.copyTransform(model.rightLeg);
        model.leftPants.copyTransform(model.leftLeg);
    }
}
