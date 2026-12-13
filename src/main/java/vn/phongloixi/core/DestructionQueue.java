package vn.phongloixi.core;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/** Version-independent queue primitive. All methods and the world adapter run on the server thread.
 * This class does not scan terrain, grant movement, bypass protection, or load chunks.
 * Use a separate instance per player and dimension, bind the adapter to that player, and
 * enforce a separate global capacity and fair scheduling across instances. */
public final class DestructionQueue {
    public record BlockPos(int x, int y, int z) {}
    public enum Offer { ACCEPTED, DUPLICATE, FULL }
    public record TickResult(int inspected, int mutationAttempts, int destroyed, int pending) {}

    /** Implementations must use non-loading chunk checks, enforce permissions and protected block
     * policy, and return true only when a block was actually removed. Must run on the world thread. */
    public interface WorldAccess {
        boolean isChunkLoaded(BlockPos pos);
        boolean mayDestroy(BlockPos pos);
        boolean destroy(BlockPos pos);
    }

    private final int capacity;
    private final ArrayDeque<BlockPos> queue = new ArrayDeque<>();
    private final Set<BlockPos> pending = new HashSet<>();

    public DestructionQueue(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be positive");
        this.capacity = capacity;
    }

    /** FULL must cause the caller to stop scanning and apply movement backpressure. */
    public Offer offer(BlockPos pos) {
        Objects.requireNonNull(pos, "pos");
        if (pending.contains(pos)) return Offer.DUPLICATE;
        if (queue.size() == capacity) return Offer.FULL;
        queue.addLast(pos);
        pending.add(pos);
        return Offer.ACCEPTED;
    }

    /** At most inspectionBudget candidates and mutationBudget mutation attempts per tick.
     * Unloaded/protected positions are dropped, never loaded; caller must revalidate the
     * collision corridor before movement and rescan later if necessary. On adapter exception
     * the current position stays queued; callers must stop the tick and report the failure.
     * The adapter must handle an exception after mutation without duplicating drops on retry. */
    public TickResult tick(WorldAccess world, int inspectionBudget, int mutationBudget) {
        Objects.requireNonNull(world, "world");
        if (inspectionBudget < 0 || mutationBudget < 0) throw new IllegalArgumentException("negative budget");
        int inspected = 0, attempts = 0, destroyed = 0;
        while (!queue.isEmpty() && inspected < inspectionBudget && attempts < mutationBudget) {
            BlockPos pos = queue.peekFirst();
            boolean broken = false;
            if (world.isChunkLoaded(pos) && world.mayDestroy(pos)) {
                attempts++;
                broken = world.destroy(pos);
            }
            queue.removeFirst();
            pending.remove(pos);
            inspected++;
            if (broken) destroyed++;
        }
        return new TickResult(inspected, attempts, destroyed, queue.size());
    }

    public int size() { return queue.size(); }
    public int capacity() { return capacity; }
    /** Clear when the world is unloaded. A separate instance is required per player and world/dimension. */
    public void clear() { queue.clear(); pending.clear(); }
}
