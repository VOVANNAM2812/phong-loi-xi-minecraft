package vn.plx;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.*;
import net.minecraft.text.Text;

final class Tuning extends Screen {
    static final Path path=FabricLoader.getInstance().getConfigDir().resolve("phongloixi-client.properties");
    static double shake;
    static int length,branches,range,bursts;
    static void read() {
        Properties props=new Properties();
        try {
            if (Files.exists(path)) try(var in=Files.newInputStream(path)){props.load(in);}
            shake=setting(props,"shake",40,0,100)*.01;
            length=setting(props,"trail",9,3,16);
            branches=setting(props,"branches",3,1,6);
            range=setting(props,"range",80,24,128);
            bursts=setting(props,"bursts",24,4,48);
            if (!Files.exists(path)) save();
        } catch(IOException e){throw new UncheckedIOException(e);}
    }
    static int setting(Properties p,String k,int fallback,int min,int max){
        try {return Math.clamp(Integer.parseInt(p.getProperty(k)),min,max);}
        catch(NumberFormatException ex){return fallback;}
    }
    static void save() {
        try { Files.writeString(path,"shake="+Math.round(shake*100)+"\ntrail="+length+
            "\nbranches="+branches+"\nrange="+range+"\nbursts="+bursts+"\n"); }
        catch(IOException ex){throw new UncheckedIOException(ex);}
    }
    Tuning(){super(Text.literal("Phong Lôi Xí"));}
    protected void init(){
        addDrawableChild(new SliderWidget(width/2-100,height/2-20,200,20,label(shake),shake){
            protected void updateMessage(){setMessage(label(value));}
            protected void applyValue(){shake=value;}
        });
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"),b->close())
            .dimensions(width/2-100,height/2+8,200,20).build());
    }
    static Text label(double amount){return Text.translatable("plx.shake",Math.round(amount*100));}
    public void removed(){save();}
}
