package vn.phongloixi.core;

import java.util.HashSet;
import java.util.Set;

/** Dependency-free test runner, not a Minecraft integration test. */
public final class DestructionQueueTest {
    static void check(boolean value, String message) { if (!value) throw new AssertionError(message); }
    static DestructionQueue.BlockPos p(int n) { return new DestructionQueue.BlockPos(n, 64, 0); }
    static final class World implements DestructionQueue.WorldAccess {
        Set<DestructionQueue.BlockPos> unloaded = new HashSet<>(), protectedBlocks = new HashSet<>(), broken = new HashSet<>();
        int permissionCalls, destroyCalls;
        boolean fail, refuse;
        public boolean isChunkLoaded(DestructionQueue.BlockPos p) { return !unloaded.contains(p); }
        public boolean mayDestroy(DestructionQueue.BlockPos p) { permissionCalls++; return !protectedBlocks.contains(p); }
        public boolean destroy(DestructionQueue.BlockPos p) {
            destroyCalls++;
            if (fail) throw new IllegalStateException("simulated failure");
            if (refuse) return false;
            return broken.add(p);
        }
    }
    public static void main(String[] args) {
        var q = new DestructionQueue(3);
        check(q.offer(p(0)) == DestructionQueue.Offer.ACCEPTED, "first offer");
        check(q.offer(p(0)) == DestructionQueue.Offer.DUPLICATE, "dedup");
        q.offer(p(1)); q.offer(p(2));
        check(q.offer(p(3)) == DestructionQueue.Offer.FULL, "capacity");
        World w = new World(); w.unloaded.add(p(0)); w.protectedBlocks.add(p(1));
        var t = q.tick(w, 2, 2);
        check(t.inspected() == 2 && t.destroyed() == 0 && t.pending() == 1, "inspection budget");
        check(w.permissionCalls == 1 && w.destroyCalls == 0, "unloaded/protected never destroyed");
        t = q.tick(w, 10, 1);
        check(t.destroyed() == 1 && w.broken.contains(p(2)), "actual removal");
        check(q.offer(p(0)) == DestructionQueue.Offer.ACCEPTED, "dedup released after drop");
        q.offer(p(3)); q.offer(p(4));
        t = q.tick(w, 10, 1);
        check(t.inspected() == 2 && t.destroyed() == 1 && t.pending() == 1, "mutation budget and FIFO");
        w.fail = true;
        try { q.tick(w, 1, 1); throw new AssertionError("exception expected"); }
        catch (IllegalStateException expected) { check(q.size() == 1, "exception retains current position"); }
        w.fail = false;
        check(q.tick(w, 0, 1).pending() == 1, "zero inspection budget");
        check(q.tick(w, 1, 0).pending() == 1, "zero mutation budget");
        check(q.tick(w, 1, 1).destroyed() == 1, "retry succeeds");
        q.offer(p(6)); q.offer(p(7)); w.refuse = true;
        t = q.tick(w, 10, 1);
        check(t.inspected() == 1 && t.mutationAttempts() == 1 && t.destroyed() == 0 && t.pending() == 1, "failed break still consumes mutation budget");
        w.refuse = false; q.clear();
        q.offer(p(9)); q.clear();
        check(q.size() == 0 && q.offer(p(9)) == DestructionQueue.Offer.ACCEPTED, "clear resets dedup");
        try { q.tick(w, -1, 1); throw new AssertionError("negative budget accepted"); }
        catch (IllegalArgumentException expected) { }
        try { new DestructionQueue(0); throw new AssertionError("zero capacity accepted"); }
        catch (IllegalArgumentException expected) { }
        System.out.println("DestructionQueueTest: PASS");
    }
}
