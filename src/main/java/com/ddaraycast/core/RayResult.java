package com.ddaraycast.core;

public record RayResult(
    double hitX,
    double hitY,
    int mapX,
    int mapY,
    double distance,
    boolean hitVertical,
    boolean hitWall
) {}
