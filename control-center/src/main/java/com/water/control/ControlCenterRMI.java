package com.water.control;

import com.water.common.BaseComponent;
import interfaces.IControlCenter;
import interfaces.IRetensionBasin;
import interfaces.ITailor;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class ControlCenterRMI extends BaseComponent implements IControlCenter {

    // List of monitored basins
    private final List<IRetensionBasin> basins = new ArrayList<>();

    public ControlCenterRMI(String name) throws RemoteException {
        super(name);
        // Start control thread
        new Thread(this::controlLoop).start();
    }

    @Override
    public void assignRetensionBasin(IRetensionBasin irb) throws RemoteException {
        synchronized (basins) {
            basins.add(irb);
        }
        System.out.println("[" + componentName + "] Took control of: " + irb.getName());
    }

    // --- Control Loop ---
    private void controlLoop() {
        System.out.println(">>> Starting control algorithm...");
        while (true) {
            try {
                synchronized (basins) {
                    for (IRetensionBasin basin : basins) {
                        try {
                            long fill = basin.getFillingPercentage();

                            // Decision Logic
                            if (fill > 90) {
                                // CRITICAL LEVEL: Emergency mode (-1) - Pass-through to prevent overflow
                                System.out.println("!!! CRITICAL (" + fill + "%) in " + basin.getName() + " -> EMERGENCY MODE");
                                basin.setWaterDischarge(-1);

                            } else if (fill > 80) {
                                // HIGH LEVEL: Open discharge (e.g. 500 m3/s)
                                System.out.println("ALARM (" + fill + "%) in " + basin.getName() + " -> Opening discharge");
                                basin.setWaterDischarge(500);

                            } else if (fill < 50) {
                                // LOW/MEDIUM LEVEL: Close gates (0 m3/s) to accumulate water
                                // Optimization: Only send command if discharge is not already 0
                                if (basin.getWaterDischarge() != 0) {
                                    System.out.println("NORM (" + fill + "%) in " + basin.getName() + " -> Closing discharge (Accumulation)");
                                    basin.setWaterDischarge(0);
                                }
                            }

                        } catch (RemoteException e) {
                            System.err.println("Lost contact with basin!");
                        }
                    }
                }
                Thread.sleep(1000); // Decision every 1 second
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    // --- MAIN ---
    public static void main(String[] args) {
        try {
            // Default name changed to English "ControlCenter1"
            String name = (args.length > 0) ? args[0] : "ControlCenter1";
            ITailor tailor = BaseComponent.getTailorWithRetry("localhost", 1099);

            ControlCenterRMI cc = new ControlCenterRMI(name);
            tailor.register(name, cc);
            System.out.println(">>> CONTROL CENTER READY: " + name);

        } catch (Exception e) { e.printStackTrace(); }
    }
}