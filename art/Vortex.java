import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

/** Authored polar fields and luminous filaments, no image inputs.
 * Units are fractions of the outer shock radius. Each quadrant is a separate UV field. */
public class Vortex {
    static final int N=768;
    static final double R=N/3.66, TAU=2*PI;
    static final int WHITE=0xf2fcff, ICE=0x33d3ff, BLUE=0x006afc, SUN=0xffb42d, AMBER=0xff6005;
    final Random random=new Random(791440);
    final BufferedImage atlas=new BufferedImage(2*N,2*N,BufferedImage.TYPE_INT_ARGB);
    final BufferedImage proof=new BufferedImage(N,N,BufferedImage.TYPE_INT_RGB);
    float[][] rgb;
    double rnd(){return random.nextDouble();}
    static double wave(double a){
        return .48*sin(4*a)+.27*sin(7*a+2.3)+.14*cos(19*a-.7)+.08*sin(37*a)+.03*sin(89*a);
    }
    static double bell(double d,double scale){return exp(-d*d/(scale*scale));}
    void add(int i,int color,double power){
        for(int ch=0;ch<3;ch++) {
            double k=((color>>(16-8*ch))&255)/255.;
            rgb[ch][i]+=power*k*k;
        }
    }
    void dot(double angle,double radius,double size,int color,double power){
        double x=N*.5+R*radius*cos(angle), y=N*.5+R*radius*sin(angle);
        int rr=(int)ceil(size*2);
        for(int j=max(0,(int)y-rr);j<=min(N-1,(int)y+rr);j++)
            for(int i=max(0,(int)x-rr);i<=min(N-1,(int)x+rr);i++){
                double d=((i-x)*(i-x)+(j-y)*(j-y))/(size*size);
                if(d<4) add(j*N+i,color,power*exp(-d)/max(1.,size));
            }
    }
    // Curves spiral in a common direction but split into progressively finer hairs.
    void filament(double a,double r,double length,double dr,double curl,double width,int color,double power,double rough){
        int count=max(6,(int)(R*1.5*(abs(length)*r+abs(dr)+abs(curl)*2)));
        double phase=rnd()*TAU;
        for(int j=0;j<=count;j++){
            double t=j/(double)count,env=sin(t*PI);
            double phi=a+length*t;
            double rad=r+dr*t+curl*env+rough*(wave(phi*4+phase)+.20*sin(t*53+phase));
            dot(phi,rad,.56+width*env,color,power*pow(env,.58)*(.92+.26*sin(phase+t*13)));
        }
    }
    void body(int layer){
        for(int y=0;y<N;y++) for(int x=0;x<N;x++){
            int i=y*N+x;
            double u=(x-N*.5)/R,v=(y-N*.5)/R,r=hypot(u,v),a=atan2(v,u);
            if(r>1.50) continue;
            if(layer==0) {
                double d=r-.431-.022*wave(a)-.014*sin(5*a+.5);
                add(i,BLUE,.32*bell(d,.090)+.55*bell(r,.067));
                add(i,WHITE,3.4*bell(d,.020)+3.5*bell(r,.018));
                add(i,ICE,.58*bell(u,.004)*bell(v,.18)+.62*bell(v,.004)*bell(u,.21));
            } else if(layer==1){
                double phi=a+1.55*r+.09*wave(a+3*r);
                double noise=.6*wave(3*phi+1.4)+.25*wave(9*phi)+.15*wave(21*phi+r);
                add(i,BLUE,(.30+.22*sin(6*phi)+.18*noise)*bell(r-.65-.065*wave(a),.19));
                add(i,ICE,(.16+.13*noise)*bell(r-.58-.08*wave(phi),.08));
            } else if(layer==2) {
                double phi=a+1.1*r+.15*wave(a+r);
                double field=wave(phi*2)+.52*wave(6*phi+r)+.28*wave(phi*14+4*r);
                double d=r-.92-.07*wave(a)-.04*field;
                add(i,AMBER,(.21+.18*wave(a*3))*bell(d,.22));
                add(i,SUN,(.36+.27*sin(5*phi)+.14*field)*bell(d,.105));
                add(i,WHITE,(.15+.12*wave(4*phi))*bell(d,.057));
            }
        }
    }
    void core(){
        for(int k=0;k<19;k++) {
            double a=rnd()*TAU;
            filament(a,.43+.04*wave(a),.55+rnd()*1.65,.045*rnd()-.021,.034*wave(a*3),
                .8+2*rnd(),k%4==0?ICE:WHITE,.80,.014);
        }
        for(int i=0;i<45;i++)
            filament(rnd()*TAU,.05+rnd()*.30,.15+rnd()*.36,.025+rnd()*.135,0,.23,WHITE,.68,.006);
        for(int i=0;i<8;i++) filament(rnd()*TAU,.015,.022,.18+.18*rnd(),0,.3,ICE,1.3,.016);
    }
    void field(){
        for(int j=0;j<185;j++){
            double a=rnd()*TAU;
            double w=.5+.5*wave(a*2);
            filament(a,.405+rnd()*.09,.03+rnd()*.25,.07+.26*rnd()+.10*w,-.01,
                .1+.53*rnd(),j%4==0?WHITE:ICE,.18+.71*rnd(),.011);
        }
        for(int j=0;j<60;j++){
            double a=rnd()*TAU;
            filament(a,.55+rnd()*.16,.45+rnd()*.98,.33*rnd(),-.12*rnd(),.31+.62*rnd(),
                j%3==0?BLUE:ICE,.37+.5*rnd(),.018);
        }
    }
    void crown(){
        for(int j=0;j<118;j++) {
            double a=rnd()*TAU;
            double r=.84+.17*rnd()+.08*wave(a);
            int color=j%5==0?WHITE:j%4==0?AMBER:SUN;
            filament(a,r,.24+.91*rnd(),.11*rnd()-.035,.115*wave(2*a),
                j%9==0?4.6:.86*rnd(),color,.21+.72*rnd(),.018);
        }
        for(int j=0;j<12;j++){
            double a=j*TAU/12+.22*rnd();
            filament(a,.71+.16*rnd(),.63+.86*rnd(),.04,.12*wave(3*a),
                2.8*rnd(),j%2==0?WHITE:ICE,.81,.016);
        }
    }
    void streamers(){
        for(int group=0;group<9;group++) {
            double a=group*TAU/9+.19*wave(group),dr=.23+.43*rnd();
            double sweep=.44+.56*rnd();
            for(int k=0;k<10;k++){
                double scale=.79+.26*rnd();
                int col=k==0?WHITE:k%3==0?SUN:k%3==1?ICE:AMBER;
                filament(a+rnd()*.09,.74+.12*rnd(),sweep*scale,dr*scale,-.04-.19*rnd(),
                    k==0?2.9:.85*rnd(),col,k==0?1.26:.51*rnd(),.004);
            }
        }
        for(int i=0;i<510;i++){
            double a=rnd()*TAU,r=.62+.98*pow(rnd(),2.65);
            dot(a,r,.55+rnd()*1.17,i%2==0?SUN:ICE,.25+1.56*rnd());
        }
    }
    static void blur(float[] in,float[] out,int radius,boolean vertical){
        int stride=vertical?N:1;
        for(int l=0;l<N;l++){
            int p=vertical?l:l*N;
            double sum=0;
            for(int i=-radius;i<N;i++){
                if (i+radius<N) sum+=in[p+(i+radius)*stride];
                if (i-radius>0) sum-=in[p+(i-radius-1)*stride];
                if (i>=0) out[p+i*stride]=(float)(sum/(2*radius+1));
            }
        }
    }
    void finish(int layer){
        float[] h=new float[N*N],v=new float[N*N];
        for(float[] c:rgb) {
            for(int radius:new int[]{2,7,19}){
                blur(c,h,radius,false);blur(h,v,radius,true);
                blur(v,h,radius,false);blur(h,v,radius,true);
                for(int i=0;i<c.length;i++) c[i]+=v[i]*(radius==2?.38f:radius==7?.21f:.115f);
            }
        }
        for(int y=0;y<N;y++) for(int x=0;x<N;x++){
            int i=y*N+x;
            double peak=max(rgb[0][i],max(rgb[1][i],rgb[2][i]));
            double exposure=layer==0?1.85:layer==1?1.15:layer==2?1.38:1.04;
            double glow=1-exp(-exposure*peak);
            double r=hypot(x-N*.5,y-N*.5)/R;
            double shade=layer==0?.74*exp(-pow(r/.405,10)):0;
            double alpha=glow+(1-glow)*shade;
            if(alpha<.008) continue;
            int argb=(int)(255*alpha)<<24,comp=0;
            for(int ch=0;ch<3;ch++){
                int s=16-8*ch;
                double emission=pow(max(0,(1-exp(-exposure*rgb[ch][i]))/max(glow,1e-9)),.77);
                double value=(emission*glow+(1-glow)*shade*(ch==2?.15:ch==1?.055:.025))/alpha;
                argb|=(int)(255*value)<<s;
                comp|=(int)(((proof.getRGB(x,y)>>s)&255)*(1-alpha)+255*value*alpha)<<s;
            }
            atlas.setRGB(x+N*(layer%2),y+N*(layer/2),argb);
            proof.setRGB(x,y,comp);
        }
    }
    void generate() throws Exception {
        for(int layer=0;layer<4;layer++){
            rgb=new float[3][N*N];
            body(layer);
            switch(layer){case 0->core();case 1->field();case 2->crown();case 3->streamers();}
            finish(layer);
        }
        ImageIO.write(atlas,"png",new File("src/main/resources/assets/phongloixi/textures/vortex.png"));
        new File("run").mkdirs();
        ImageIO.write(proof,"png",new File("run/vortex-proof.png"));
    }
    public static void main(String[] args) throws Exception {new Vortex().generate();}
}
