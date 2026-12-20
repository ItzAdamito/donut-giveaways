package dev.donutgiveaway.client.sim;

/** A short-lived effect: a zap line between two actors, or an expanding ring ("boom"). */
final class Fx {
    double x1;
    double y1;
    double x2;
    double y2;
    int ttl;
    int max;
    int color;
    boolean boom;
}
