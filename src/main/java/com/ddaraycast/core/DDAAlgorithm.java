package com.ddaraycast.core;

public class DDAAlgorithm {
    public static final double MAX_DISTANCE = 100.0; // Max tiles to trace

    public static RayResult castRay(GridMap map, double startX, double startY, double angle) {
        double rayDirX = Math.cos(angle);
        double rayDirY = Math.sin(angle);

        int mapX = (int) Math.floor(startX);
        int mapY = (int) Math.floor(startY);

        double deltaDistX = (rayDirX == 0) ? 1e30 : Math.abs(1 / rayDirX);
        double deltaDistY = (rayDirY == 0) ? 1e30 : Math.abs(1 / rayDirY);

        double sideDistX;
        double sideDistY;
        int stepX;
        int stepY;

        if (rayDirX < 0) {
            stepX = -1;
            sideDistX = (startX - mapX) * deltaDistX;
        } else {
            stepX = 1;
            sideDistX = (mapX + 1.0 - startX) * deltaDistX;
        }

        if (rayDirY < 0) {
            stepY = -1;
            sideDistY = (startY - mapY) * deltaDistY;
        } else {
            stepY = 1;
            sideDistY = (mapY + 1.0 - startY) * deltaDistY;
        }

        boolean hit = false;
        boolean hitVertical = false;

        // Perform DDA
        double distance = 0.0;
        while (!hit && distance < MAX_DISTANCE) {
            if (sideDistX < sideDistY) {
                sideDistX += deltaDistX;
                mapX += stepX;
                hitVertical = true;
            } else {
                sideDistY += deltaDistY;
                mapY += stepY;
                hitVertical = false;
            }
            
            // Calculate Euclidean distance so far to prevent infinite loops/bounds issues
            double perpWallDist;
            if (hitVertical) {
                perpWallDist = (mapX - startX + (1 - stepX) / 2.0) / rayDirX;
            } else {
                perpWallDist = (mapY - startY + (1 - stepY) / 2.0) / rayDirY;
            }
            // Just an approximation for max distance check, exact dist calc happens later
            distance = perpWallDist;
            
            if (map.isWall(mapX, mapY)) {
                hit = true;
            }
        }

        double exactHitX, exactHitY;
        double finalDistance;

        if (hit) {
            // Calculate exact hit point
            if (hitVertical) {
                exactHitX = mapX + (stepX == -1 ? 1.0 : 0.0);
                // line equation: y = startY + (exactHitX - startX) * (rayDirY / rayDirX)
                exactHitY = startY + (exactHitX - startX) * (rayDirY / rayDirX);
            } else {
                exactHitY = mapY + (stepY == -1 ? 1.0 : 0.0);
                exactHitX = startX + (exactHitY - startY) * (rayDirX / rayDirY);
            }
            finalDistance = Math.hypot(exactHitX - startX, exactHitY - startY);
        } else {
            // No hit, ray reached max distance
            exactHitX = startX + rayDirX * MAX_DISTANCE;
            exactHitY = startY + rayDirY * MAX_DISTANCE;
            finalDistance = MAX_DISTANCE;
        }

        return new RayResult(exactHitX, exactHitY, mapX, mapY, finalDistance, hitVertical, hit);
    }
}
