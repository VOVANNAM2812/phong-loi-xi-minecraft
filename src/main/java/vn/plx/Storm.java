package vn.plx;

import com.mojang.serialization.Codec;
import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.*;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import static net.minecraft.server.command.CommandManager.literal;

public final class Storm implements ModInitializer {
    static Identifier id(String name){return Identifier.of("phongloixi",name);}
    static final AttachmentType<Boolean> UNLOCK=AttachmentRegistry.create(id("unlock"),
        b->b.persistent(Codec.BOOL).copyOnDeath());
    static final AttachmentType<Reserve> POWER=AttachmentRegistry.create(id("power"),
        b->b.persistent(Codec.INT.listOf().xmap(Reserve::restore,Reserve::save)).copyOnDeath());
    public static final AttachmentType<Vec3d> TARGET=AttachmentRegistry.create(id("target"));
    private static final Map<ServerPlayerEntity,Flight> flights=new LinkedHashMap<>();
    static final Map<String,SoundEvent> sounds=new HashMap<>();
    static final Item SEAL=new Item(new Item.Settings().maxCount(1).rarity(Rarity.EPIC)){
        @Override public TypedActionResult<ItemStack> use(World w,PlayerEntity p,Hand hand) {
            var stack=p.getStackInHand(hand);
            if (!w.isClient) {
                if (!p.getAttachedOrElse(UNLOCK,false)) {
                    p.setAttached(UNLOCK,true);
                    if (!p.isCreative()) stack.decrement(1);
                    sound((ServerPlayerEntity)p,"deploy",.8f);
                }
                p.sendMessage(Text.translatable("plx.unlocked"),true);
            }
            return TypedActionResult.success(stack,w.isClient);
        }
    };
    private static int soundTick, voices;
    static void sound(ServerPlayerEntity p,String name,float volume) {
        soundAt(p,p.getPos(),name,volume);
    }
    static void soundAt(ServerPlayerEntity p,Vec3d at,String name,float volume) {
        int tick=p.getServer().getTicks();
        if (soundTick!=tick) {soundTick=tick; voices=0;}
        if (voices++>=12) return;
        p.getWorld().playSound(null,at.x,at.y,at.z,sounds.get(name),
            SoundCategory.PLAYERS,volume,.94f+p.getRandom().nextFloat()*.12f);
    }
    static void send(ServerPlayerEntity p,net.minecraft.network.packet.CustomPayload payload) {
        if (ServerPlayNetworking.canSend(p,payload.getId())) ServerPlayNetworking.send(p,payload);
    }
    private static final AttachmentType<Integer> NOTICE=AttachmentRegistry.create(id("notice"));
    static boolean tickNotice(ServerPlayerEntity p) {
        int now=p.getServer().getTicks();
        if (now-p.getAttachedOrElse(NOTICE,-40)<40) return false;
        p.setAttached(NOTICE,now);
        return true;
    }
    static void forget(ServerPlayerEntity p) {
        var f=flights.remove(p);
        if (f!=null) f.stop();
        p.removeAttached(TARGET);
    }
    public void onInitialize(){
        Rules.read();
        Registry.register(Registries.ITEM,id("seal"),SEAL);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries->entries.add(SEAL));
        for (String name:List.of("deploy","retract","hum","wind","blink","shot","impact","thunder","debris","charge")) {
            sounds.put(name,Registry.register(Registries.SOUND_EVENT,id(name),SoundEvent.of(id(name))));
        }
        PayloadTypeRegistry.playC2S().register(Net.Intent.ID,Net.Intent.CODEC);
        PayloadTypeRegistry.playS2C().register(Net.Pose.ID,Net.Pose.CODEC);
        PayloadTypeRegistry.playS2C().register(Net.Flash.ID,Net.Flash.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Net.Intent.ID,(v,ctx)->{
            ServerPlayerEntity p=ctx.player();
            if (Flight.allowed(p) && ServerPlayNetworking.canSend(p,Net.Pose.ID)) {
                flights.computeIfAbsent(p,Flight::new).input.accept(v.bits(),ctx.server().getTicks());
            } else if (Controls.has(v.bits(),Controls.OPEN) && tickNotice(p))
                p.sendMessage(Text.translatable("plx.locked"),true);
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler,s)->forget(handler.player));
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((p,a,b)->forget(p));
        ServerLifecycleEvents.SERVER_STOPPED.register(s->{
            flights.values().forEach(f->f.quarry.clear()); flights.clear();
        });
        EntityTrackingEvents.START_TRACKING.register((entity,viewer)->{
            if (entity instanceof ServerPlayerEntity p && flights.containsKey(p)) send(viewer,flights.get(p).pose());
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            int tick=server.getTicks();
            var budget=new Quarry.Budget(16384,Rules.edits*2,Rules.micros*2000L);
            var players=server.getPlayerManager().getPlayerList();
            for (var p:List.copyOf(flights.keySet())) if (!players.contains(p)) forget(p);
            int count=players.size();
            for(int i=0;i<count;i++) {
                var p=players.get(Math.floorMod(tick+i,count));
                if (!Flight.allowed(p)) {if (flights.containsKey(p)) forget(p);continue;}
                if (flights.containsKey(p) || !p.getAttachedOrElse(POWER,Reserve.FULL).equals(Reserve.FULL))
                    flights.computeIfAbsent(p,Flight::new).tick(tick,budget);
            }
        });
        CommandRegistrationCallback.EVENT.register((dispatcher,registry,environment)->
            dispatcher.register(literal("phongloixi").requires(s->s.hasPermissionLevel(2))
                .then(literal("unlock").executes(ctx->{
                    var p=ctx.getSource().getPlayerOrThrow();p.setAttached(UNLOCK,true);
                    p.sendMessage(Text.translatable("plx.unlocked"),true);return 1;
                })).then(literal("lock").executes(ctx->{
                    var p=ctx.getSource().getPlayerOrThrow();forget(p);p.removeAttached(UNLOCK);return 1;
                }))));
    }
}
