package vn.plx;

record Reserve(int energy, int blink, int shot, int storm) {
    static final Reserve FULL=new Reserve(100,0,0,0);
    static int clamp(int x,int max) {return Math.max(0,Math.min(x,max));}
    static Reserve restore(java.util.List<Integer> values) {
        if (values.size()!=4) return FULL;
        return new Reserve(clamp(values.get(0),100),clamp(values.get(1),40),
            clamp(values.get(2),12),clamp(values.get(3),120));
    }
    java.util.List<Integer> save() {return java.util.List.of(energy,blink,shot,storm);}
    Reserve tick(boolean regen) {
        return new Reserve(Math.min(100,energy+(regen?1:0)),Math.max(0,blink-1),
            Math.max(0,shot-1),Math.max(0,storm-1));
    }
    Reserve spend(int skill, boolean free) {
        int cost=switch(skill) {
            case Controls.BLINK -> blink==0?18:-1;
            case Controls.SHOT -> shot==0?10:-1;
            case Controls.CHARGE -> storm==0?40:-1;
            case Controls.BOOST -> 1;
            default -> -1;
        };
        if (cost<0 || (!free && energy<cost)) return null;
        return new Reserve(free?energy:energy-cost,skill==Controls.BLINK?40:blink,
            skill==Controls.SHOT?12:shot,skill==Controls.CHARGE?120:storm);
    }
}
