package vn.plx;

import java.util.*;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.*;
import net.minecraft.util.math.*;
import net.minecraft.world.RaycastContext;
import static vn.plx.Controls.*;
import static vn.plx.Net.Flash.*;

final class Flight {
    final ServerPlayerEntity p;
    final Controls input=new Controls();
    final Quarry quarry=new Quarry();
    private final ArrayDeque<Bolt> bolts=new ArrayDeque<>();
    private record Bolt(Vec3d at,Vec3d step,int ttl) {}
    private Vec3d velocity=Vec3d.ZERO, aim;
    private boolean open,hover,drill,fast,blinked;
    private int deploy,charge,cast,toggle,previous,warningDelay;
    private Reserve power;
    private Posture body;
    private Vec3d actual=Vec3d.ZERO;

    Flight(ServerPlayerEntity p) {
        this.p=p;
        body=Posture.upright(p.getYaw());
        power=p.getAttachedOrElse(Storm.POWER,Reserve.FULL);
    }
    static boolean allowed(ServerPlayerEntity p) {
        return p.isAlive() && !p.isRemoved() && !p.isSpectator() && !p.hasVehicle() && !p.isSleeping()
            && !p.isFallFlying() && (p.isCreative() || p.getAttachedOrElse(Storm.UNLOCK,false));
    }
    Net.Pose pose() {
        int flags=(open?Net.ACTIVE:0)|(hover?Net.STILL:0)|(fast?Net.FAST:0)
            |(blinked?Net.BLINKED:0)|(drill?Net.DRILL:0)|(cast>0 || charge>0?Net.CAST:0);
        return new Net.Pose(p.getId(),flags,power.energy(),charge,p.getPos(),actual,body);
    }
    void stop() {
        boolean was=open;
        open=hover=fast=drill=blinked=false; velocity=Vec3d.ZERO;
        if (charge>0 && !p.isRemoved()) flash(CANCEL,aim,aim);
        charge=cast=deploy=0; bolts.clear();quarry.clear();
        p.removeAttached(Storm.TARGET);
        if (was && !p.isRemoved()) {
            p.setVelocity(Vec3d.ZERO);
            if (!p.isDisconnected()) sync(true);
        }
    }
    private void sync(boolean everyone) {
        var pose=pose();
        Storm.send(p,pose);
        if (everyone) for(var viewer:PlayerLookup.tracking(p)) Storm.send(viewer,pose);
        previous=pose.flags();
    }
    void tick(int tick,Quarry.Budget budget) {
        blinked=false;
        var old=power;
        int keys=input.sample(tick);
        if (toggle>0) toggle--;
        if (cast>0) cast--;
        if (warningDelay>0) warningDelay--;
        if (has(keys,OPEN) && toggle==0 && ServerPlayNetworking.canSend(p,Net.Pose.ID)) {
            toggle=10;
            if (open) {
                stop();
                Storm.sound(p,"retract",.7f);
                p.requestTeleport(p.getX(),p.getY(),p.getZ());
            } else {
                open=true; deploy=8;body=Posture.upright(p.getYaw());actual=Vec3d.ZERO;
                p.setAttached(Storm.TARGET,p.getPos());
                Storm.sound(p,"deploy",.8f);
            }
        }
        power=power.tick(!has(keys,BOOST) && !fast && charge==0);
        if (open) {
            if (has(keys,HOVER)) hover=!hover;
            if (has(keys,DIG) && Rules.terrain && p.canModifyBlocks()) drill=!drill;
            actual=Vec3d.ZERO;
            if (deploy>0) deploy--;
            else active(keys,tick,budget);
            body=body.step(actual,p.getYaw(),hover);
            p.fallDistance=0;
            p.setVelocity(Vec3d.ZERO);
            p.networkHandler.syncWithPlayerPosition();
            p.getServerWorld().getChunkManager().updatePosition(p);
            sync(previous!=pose().flags() || tick%2==0);
        }
        if (!power.equals(old)) p.setAttached(Storm.POWER,power);
    }
    private boolean pay(int skill) {
        var next=power.spend(skill,p.isCreative() && Rules.free);
        if (next==null) return false;
        power=next;
        return true;
    }
    void active(int keys,int tick,Quarry.Budget budget) {
        var w=p.getServerWorld();
        var look=p.getRotationVec(1);
        if (has(keys,BLINK) && power.blink()==0) {
            Vec3d target=blink(w,p.getBoundingBox(),p.getPos(),look);
            if (target.squaredDistanceTo(p.getPos())>=1 && pay(BLINK)) {
                blinked=true;
                flash(RIFT,p.getPos().add(0,1,0),target.add(0,1,0));
                Storm.sound(p,"blink",.8f);
                quarry.cancelTunnel();
                if (!hover && has(keys,BOOST)) {
                    // The validated jump and this tick's boost step share one authoritative pose.
                    // A vanilla teleport acknowledgement would rewind the player to the pre-step target.
                    p.setPosition(target);
                } else {
                    p.requestTeleport(target.x,target.y,target.z);
                }
                cast=6;
            }
        }
        if (has(keys,SHOT) && bolts.size()<3 && pay(SHOT)) {
            bolts.add(new Bolt(p.getEyePos(),look.multiply(4),16));
            Storm.sound(p,"shot",.7f);cast=7;
        }
        for(int n=bolts.size();n>0;n--) advance(w,bolts.remove());
        if (has(keys,CHARGE) && (charge>0 || warningDelay==0) && power.storm()==0 && (power.energy()>=40 || (p.isCreative() && Rules.free))) {
            if (charge==0) {
                warningDelay=30;
                aim=trace(w,p.getEyePos(),look,32);
                flash(WARN,aim,aim);Storm.sound(p,"charge",.7f);
            }
            if (++charge>=30) {
                if (p.squaredDistanceTo(aim)<=40*40 && Quarry.loaded(w,new Box(aim,aim).expand(.01)) && pay(CHARGE)) {
                    impact(w,aim,true);cast=12;
                }
                charge=0;
            }
        } else {
            if (charge>0) flash(CANCEL,aim,aim);
            charge=0;
        }

        int forward=axis(keys,FORWARD,BACK), side=axis(keys,LEFT,RIGHT),up=axis(keys,UP,DOWN);
        fast=!hover && has(keys,BOOST) && pay(BOOST);
        if (blinked && !fast) velocity=Vec3d.ZERO;
        if (fast && forward==0 && side==0 && up==0) forward=1;
        Vec3d wish=look.multiply(forward).add(Vec3d.fromPolar(0,p.getYaw()-90).multiply(side)).add(0,up,0);
        Vec3d desired=wish.normalize().multiply(fast?2.5:.78);
        velocity=hover?Vec3d.ZERO:velocity.lerp(desired,fast?.32:.42);
        if (velocity.lengthSquared()<.0001) velocity=Vec3d.ZERO;
        var box=p.getBoundingBox();
        boolean loaded=Quarry.loaded(w,box.stretch(velocity));
        // Reserve the surcharge before scheduling edits. Commit it only if stone was removed.
        Reserve digging=fast && drill && loaded && velocity.lengthSquared()>.01
            ?power.spend(DIG,p.isCreative() && Rules.free):null;
        boolean bore=digging!=null;
        if (bore) {
            Vec3d at=box.getCenter();
            quarry.bore(at,at.add(velocity));
        } else quarry.cancelTunnel();
        if (quarry.run(p,budget)) power=Objects.requireNonNull(digging);
        if (loaded && (!bore || !quarry.busy())) {
            Vec3d before=p.getPos();
            p.move(MovementType.SELF,velocity);
            velocity=p.getPos().subtract(before);
            actual=velocity;
        } else if (!loaded) velocity=Vec3d.ZERO;
        if (fast && tick%16==0) Storm.sound(p,"wind",.5f);
        if (!fast && tick%52==0) Storm.sound(p,"hum",.23f);
    }
    static Vec3d blink(ServerWorld w,Box box,Vec3d start,Vec3d look) {
        Vec3d step=look.normalize().multiply(.25);
        int n=0;
        while(n<80) {
            Box sweep=box.offset(step.multiply(n)).stretch(step);
            if (!Quarry.loaded(w,sweep) || !w.isSpaceEmpty(null,sweep) || w.containsFluid(sweep)) break;
            n++;
        }
        return start.add(step.multiply(n));
    }
    private Vec3d trace(ServerWorld w,Vec3d source,Vec3d dir,int range) {
        Vec3d end=source;
        for (int i=1;i<=range;i++) {
            var next=source.add(dir.multiply(i));
            if (!Quarry.loaded(w,new Box(end,next).expand(.01))) break;
            end=next;
        }
        return ray(w,source,end).getPos();
    }
    private BlockHitResult ray(ServerWorld w,Vec3d a,Vec3d b) {
        return w.raycast(new RaycastContext(a,b,RaycastContext.ShapeType.COLLIDER,RaycastContext.FluidHandling.NONE,p));
    }
    private boolean enemy(LivingEntity e) {
        return e!=p && e.isAlive() && !e.isSpectator() && !p.isTeammate(e)
            && (!(e instanceof PlayerEntity other) || (Rules.pvp && p.getServer().isPvpEnabled() && p.shouldDamagePlayer(other)));
    }
    private void advance(ServerWorld w,Bolt b) {
        Vec3d a=b.at(),end=a.add(b.step());
        if (!Quarry.loaded(w,new Box(a,end).expand(.15))) return;
        BlockHitResult block=ray(w,a,end);
        end=block.getPos();
        boolean hit=block.getType()!=HitResult.Type.MISS;
        for (var e:w.getEntitiesByClass(LivingEntity.class,new Box(a,end).expand(.3),this::enemy)) {
            var bounds=e.getBoundingBox().expand(.15);
            Optional<Vec3d> point=bounds.contains(a)?Optional.of(a):bounds.raycast(a,end);
            if (point.isPresent()){end=point.get();hit=true;}
        }
        flash(ARC,a,end);
        if (hit) impact(w,end,false);
        else if (b.ttl()>1) bolts.add(new Bolt(end,b.step(),b.ttl()-1));
    }
    private void impact(ServerWorld w,Vec3d at,boolean aoe) {
        int radius=aoe?9:3;
        for (var e:w.getEntitiesByClass(LivingEntity.class,new Box(at,at).expand(radius),this::enemy)) {
            if (e.getBoundingBox().squaredMagnitude(at)<=radius*radius)
                e.damage(w.getDamageSources().lightningBolt(),aoe?16:10);
        }
        quarry.crater(at,aoe?8:3);
        flash(aoe?THUNDER:IMPACT,at,at);
        Storm.soundAt(p,at,aoe?"thunder":"impact",aoe?2.5f:1.3f);
    }
    private void flash(int type,Vec3d a,Vec3d b) {
        var fx=new Net.Flash(type,p.getRandom().nextInt(),a,b);
        for (var viewer:PlayerLookup.around(p.getServerWorld(),a,96)) Storm.send(viewer,fx);
    }
}
