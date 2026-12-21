package dev.donutgiveaway.client.sim;

import dev.donutgiveaway.client.Entry;

/** One entrant inside a simulation. Coordinates are unit-space (-1..1). */
final class Actor {
    final Entry e;
    double x;
    double y;
    /** Position before the latest tick, for smooth drawing. */
    double px;
    double py;
    double tx;
    double ty;
    double score;
    /** Velocity (knockback, steering and racing speed). */
    double vx;
    double vy;
    boolean alive = true;

    Actor(Entry e) {
        this.e = e;
    }
}
