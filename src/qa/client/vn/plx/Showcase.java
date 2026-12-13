package vn.plx;

import java.io.File;
import java.util.UUID;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.*;
import net.minecraft.world.gen.*;
import net.minecraft.world.level.LevelInfo;

/** Opt-in disposable QA run. Only ever creates a new level, with a random directory name. */
public final class Showcase implements ClientModInitializer {
    private boolean started;
    private int tick;
    private String world;
    @Override public void onInitializeClient() {
        if (!new File("plx-test-only").isFile()) return;
        ClientTickEvents.END_CLIENT_TICK.register(this::step);
    }
    private void step(MinecraftClient c) {
        if (!started && c.currentScreen instanceof TitleScreen && c.getOverlay()==null) {
            started=true;
            world="plx-qa-"+UUID.randomUUID();
            var info=new LevelInfo(world,GameMode.CREATIVE,false,Difficulty.PEACEFUL,true,
                new GameRules(),DataConfiguration.SAFE_MODE);
            c.createIntegratedServerLoader().createAndStart(world,info,new GeneratorOptions(44117L,false,false),
                regs->regs.get(RegistryKeys.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).createDimensionsRegistryHolder(),c.currentScreen);
            return;
        }
        if (!started || c.player==null || c.world==null || c.getServer()==null || c.currentScreen!=null) return;
        if (!c.getServer().getSaveProperties().getLevelName().equals(world)) throw new IllegalStateException("unexpected world");
        tick++;
        if (tick>=5) { c.player.setYaw(tick>=155?180:0); c.player.setPitch(0); }
        if (tick==2) {
            c.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            c.options.hudHidden=true;
            c.getServer().execute(()->{
                var s=c.getServer();
                var p=s.getPlayerManager().getPlayerList().getFirst();
                var w=p.getServerWorld();
                p.teleport(w,.5,-51,.5,0,0);
                w.setTimeOfDay(11000);
                for(int z=15;z<34;z++) for(int x=-20;x<=20;x++) {
                    int top=(int)(-39-.6*Math.abs(x)-.76*Math.abs(z-25)+Math.sin(x*.8+z)*1.3);
                    for(int y=-60;y<=top;y++) w.setBlockState(new BlockPos(x,y,z),
                        (y==top?Blocks.GRASS_BLOCK:y>top-2?Blocks.DIRT:Blocks.STONE).getDefaultState(),2);
                }
            });
        }
        int bits=switch(tick){
            case 12,213->Controls.OPEN;
            case 33,62->Controls.HOVER;
            case 70->Controls.SHOT;
            case 125->Controls.DIG;
            case 174->Controls.BLINK;
            default->tick>=80 && tick<112?Controls.CHARGE:tick>=126 && tick<154?Controls.BOOST|Controls.FORWARD:0;
        };
        ClientPlayNetworking.send(new Net.Intent(bits));
        if (tick==35) c.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
        if (tick==60) c.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        if (tick==116) c.options.hudHidden=false;
        if (tick==155) c.player.setYaw(180);
        if (tick==187) c.options.setPerspective(Perspective.FIRST_PERSON);
        if (tick==193) c.options.setPerspective(Perspective.FIRST_PERSON);
        if (tick==207) c.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        if (tick==18 || tick==30 || tick==44 || tick==52 || tick==68 || tick==73 || tick==98 || tick==113 || tick==133 ||
            tick==140 || tick==148 || tick==171 || tick==178 || tick==190 || tick==202 || tick==217) {
            ScreenshotRecorder.saveScreenshot(c.runDirectory,"scene-"+tick+".png",c.getFramebuffer(),msg->{});
            System.out.println("PLX QA tick="+tick+" location="+c.player.getPos()+" state="+c.player.hasAttached(Storm.TARGET)+" FPS="+c.getCurrentFps());
        }
        if (tick==230) c.scheduleStop();
    }
}
