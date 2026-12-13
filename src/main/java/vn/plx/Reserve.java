package vn.plx;

import java.util.List;

record Reserve(int energy, int blink, int shot, int storm) {
    static final int MAX=2400, BLINK_TICKS=4, DIG_EXTRA=3;
    static final Reserve FULL=new Reserve(MAX,0,0,0);

    static Reserve restore(List<Integer> values) {
        if (values.size()!=4 && values.size()!=5) return FULL;
        // 0.1.0 stored only four fields, relative to a 100-point bar.
        int capacity=values.size()==4?100:values.get(4);
        if (capacity<1) return FULL;
        long current=Math.clamp(values.get(0),0,capacity);
        return new Reserve((int)(current*MAX/capacity),Math.clamp(values.get(1),0,BLINK_TICKS),
            Math.clamp(values.get(2),0,12),Math.clamp(values.get(3),0,120));
    }
    List<Integer> save() {return List.of(energy,blink,shot,storm,MAX);}
    Reserve tick(boolean regen) {
        return new Reserve(Math.min(MAX,energy+(regen?2:0)),Math.max(0,blink-1),
            Math.max(0,shot-1),Math.max(0,storm-1));
    }
    Reserve spend(int skill, boolean free) {
        int cost=switch(skill) {
            case Controls.BLINK -> blink==0?18:-1;
            case Controls.SHOT -> shot==0?10:-1;
            case Controls.CHARGE -> storm==0?40:-1;
            case Controls.BOOST -> 1;
            case Controls.DIG -> DIG_EXTRA;
            default -> -1;
        };
        if (cost<0 || (!free && energy<cost)) return null;
        return new Reserve(free?energy:energy-cost,skill==Controls.BLINK?BLINK_TICKS:blink,
            skill==Controls.SHOT?12:shot,skill==Controls.CHARGE?120:storm);
    }
}
