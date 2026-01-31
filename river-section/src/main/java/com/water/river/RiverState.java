package com.water.river;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Represents the simulation state of a River Section.
 * Acts as a delay buffer (conveyor belt) for water.
 */
public class RiverState {

    private final int delay; // Delay in seconds
    private final Queue<Integer> waterSegments;

    private int currentRainfall;
    private int currentRealDischarge;

    /**
     * @param delay Time in seconds for water to travel through this section.
     */
    public RiverState(int delay) {
        this.delay = delay;
        this.waterSegments = new LinkedList<>();
        this.currentRainfall = 0;
        this.currentRealDischarge = 0;

        for (int i = 0; i < delay; i++) {
            waterSegments.add(0);
        }
    }

    public synchronized void setRainfall(int rainfall) {
        this.currentRainfall = rainfall;
        System.out.println("[State] Rainfall set to: " + rainfall);
    }

    public synchronized void setRealDischarge(int realDischarge) {
        this.currentRealDischarge = realDischarge;
    }

    public synchronized int tick() {
        // 1. Water leaving the river
        Integer outflow = waterSegments.poll();
        if (outflow == null) outflow = 0;

        // 2. Water entering the river
        int newSegment = currentRealDischarge + currentRainfall;
        waterSegments.add(newSegment);

        return outflow;
    }

    public synchronized java.util.List<Integer> getSegmentsSnapshot() {
        return new java.util.ArrayList<>(waterSegments);
    }
}