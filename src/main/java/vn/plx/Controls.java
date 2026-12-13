package vn.plx;

final class Controls {
    static final int OPEN=1, HOVER=2, BOOST=4, BLINK=8, SHOT=16, CHARGE=32, DIG=64,
        FORWARD=128, BACK=256, LEFT=512, RIGHT=1024, UP=2048, DOWN=4096;
    static final int EDGES=OPEN|HOVER|BLINK|SHOT|DIG;
    int keys, accepted, last=-100, edges;
    boolean accept(int bits, int tick) {
        if ((bits & ~8191)!=0 || (bits & (FORWARD|BACK))==(FORWARD|BACK)
            || (bits & (LEFT|RIGHT))==(LEFT|RIGHT) || (bits & (UP|DOWN))==(UP|DOWN)) return false;
        if (tick!=last) accepted=0;
        if (++accepted>3) return false;
        last=tick;
        edges |= bits & EDGES;
        keys=bits & ~EDGES;
        return true;
    }
    int sample(int tick) {
        if (tick-last>6) keys=0;
        int out=keys|edges;
        edges=0;
        return out;
    }
    static boolean has(int keys,int flag){ return (keys & flag)!=0; }
    static int axis(int keys,int positive,int negative) {
        return has(keys,positive)?1:has(keys,negative)?-1:0;
    }
}
