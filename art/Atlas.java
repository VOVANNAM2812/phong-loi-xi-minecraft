import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** UV along shaft (x), four palettes in strips of 64 texels. */
class Atlas {
    static int rgb(double r,double g,double b) {
        return 0xff000000|Math.clamp((int)r,0,255)<<16|Math.clamp((int)g,0,255)<<8|Math.clamp((int)b,0,255);
    }
    static void write(BufferedImage image,String name) throws Exception {
        File file=new File("src/main/resources/assets/phongloixi/textures/"+name+".png");
        file.getParentFile().mkdirs();
        ImageIO.write(image,"png",file);
    }
    public static void main(String[] args) throws Exception {
        var feather=new BufferedImage(256,256,2);
        var glow=new BufferedImage(256,256,2);
        var rng=new java.util.Random(431);
        for(int i=0;i<256;i++) for(int j=0;j<256;j++){
            int row=j/64;
            double u=i/255.,v=(j%64-31.5)/32,edge=Math.abs(v);
            double phase=i-edge*(28-10*u)+3*Math.sin(12*u);
            double barb=.75+.21*Math.cos(phase*1.47)+rng.nextDouble()*.14;
            double glint=Math.pow(Math.max(0,Math.cos(phase*.074+row)),6);
            double tone=barb*(.7+.5*u+.35*glint)*(v<0?1.15:.77);
            boolean gold=row==3 || row==2 && u<.28;
            int color=gold?rgb(211*tone,123*tone,43*tone):rgb(12+10*tone,(46+row*24)*tone,(74+row*26)*tone);
            if(edge<.085) color=gold?0xffffdf85:0xff67cfdb;
            if(edge>.86) color=gold?0xfff0ad48:0xff2289a3;
            if(edge>.80 && (int)(phase+50)%23<2) continue;
            feather.setRGB(i,j,color);
            if(edge<.035 || edge>.94 && glint>.1 || edge<.78 && glint>.64 && barb>1.01)
                glow.setRGB(i,j,gold?0xffffe79b:0xff6cf4ff);
        }
        write(feather,"wing");write(glow,"veins");
        var icon=new BufferedImage(32,32,2);
        for(int x=0;x<32;x++) for(int y=0;y<32;y++){
            int d=Math.abs(2*x-31),h=y-16;
            int c=0;
            if(d+2*Math.abs(h)<24)c=0xff102939;
            if(Math.abs(d+2*Math.abs(h)-21)<=1)c=0xfff4aa44;
            for(int k=0;k<4;k++) {
                double z=15+k*2.2-d*d*.014;
                if(d>5 && d<31-k*4 && y>=z-2.5 && y<z+.2)c=y<z-1.4?0xffaeffff:0xff11afb9;
            }
            int a=x-16;
            if(y>=4 && y<=17 && a>=3-(y-4)*.67 && a<=7-(y-4)*.6 ||
               y>=14 && y<=28 && a>=2-(y-14)*.55 && a<=6-(y-14)*.82 ||
               y>=14 && y<18 && a>=-4 && a<5)c=y%5==0?0xffffc44d:0xffffefaf;
            icon.setRGB(x,y,c);
        }
        write(icon,"item/seal");
    }
}
