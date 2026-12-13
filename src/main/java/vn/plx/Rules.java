package vn.plx;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

final class Rules {
    static boolean terrain, whitelist, pvp, free;
    static int radius, edits, micros;
    private static int number(Properties p,String key,int fallback,int min,int max) {
        try {return Math.clamp(Integer.parseInt(p.getProperty(key)),min,max);}
        catch(NumberFormatException ignored){return fallback;}
    }
    static void read(){
        Path file=FabricLoader.getInstance().getConfigDir().resolve("phongloixi-server.properties");
        var p=new Properties();
        try {
            if (!Files.exists(file)) Files.writeString(file,"""
                terrain=true
                whitelist=false
                pvp=false
                creativeFree=true
                radius=4
                edits=192
                micros=2500
                """);
            try (var in=Files.newInputStream(file)){p.load(in);}
        } catch(IOException e){throw new UncheckedIOException(e);}
        terrain=Boolean.parseBoolean(p.getProperty("terrain","false"));
        whitelist=Boolean.parseBoolean(p.getProperty("whitelist","false"));
        pvp=Boolean.parseBoolean(p.getProperty("pvp","false"));
        free=Boolean.parseBoolean(p.getProperty("creativeFree","true"));
        radius=number(p,"radius",4,4,6);
        edits=number(p,"edits",192,16,256);
        micros=number(p,"micros",2500,250,5000);
    }
}
