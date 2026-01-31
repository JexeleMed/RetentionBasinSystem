package com.water.retention;
import interfaces.IRetensionBasin;
/**
 * Represents the physical state of the Retention Basin.
 * STRICT implementation of naming conventions from the specification.
 */
public class BasinState {

    private final long maxCapacity;
    private double currentVolume;

    private int waterDischarge;
    private int waterInflow;

    public BasinState(long maxCapacity) {
        this.maxCapacity = maxCapacity;
        this.currentVolume = 0;
        this.waterDischarge = 0;
        this.waterInflow = 0;
    }

    // --- LOGIC LAYER ---

    public synchronized void setWaterDischarge(int waterDischarge) {
        this.waterDischarge = waterDischarge;
        System.out.println("[State] Water Discharge set to: " + waterDischarge);
    }

    public synchronized int getWaterDischarge() {
        return waterDischarge;
    }

    // Spec: void setWaterInflow(int waterInflow, int port)
    // Note: Simulate the logic here. In a full implementation,
    //  might store inflows in a Map<Port, Inflow> to sum them up.
    // For now, just taking the value.
    public synchronized void setWaterInflow(int waterInflow) {
        this.waterInflow = waterInflow;
    }

    // Helper
    public synchronized int getWaterInflow() {
        return waterInflow;
    }

    public synchronized long getFillingPercentage() {
        if (maxCapacity == 0) return 0;
        return (long) ((currentVolume / maxCapacity) * 100);
    }

    public synchronized double getCurrentVolume() {
        return currentVolume;
    }

    /**
     * Simulation Step.
     */
    /**
     * @return real amount of water
     */
    public synchronized int tick() {
        currentVolume += waterInflow;

        int potentialOutflow = waterDischarge;

        int realOutflow = potentialOutflow;

        if (currentVolume < potentialOutflow) {
            realOutflow = (int) currentVolume;
        }

        currentVolume -= realOutflow;

        if (currentVolume < 0) currentVolume = 0;

        if (currentVolume > maxCapacity) {
            double overflow = currentVolume - maxCapacity;
            realOutflow += (int) overflow;

            currentVolume = maxCapacity;
        }

        return realOutflow;
    }
}