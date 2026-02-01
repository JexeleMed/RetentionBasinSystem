package com.water.environment;

import com.water.common.BaseComponent;
import interfaces.IEnvironment;
import interfaces.IRiverSection;
import interfaces.ITailor;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class EnvironmentRMI extends BaseComponent implements IEnvironment {

    private final List<IRiverSection> rivers = new ArrayList<>();
    private final Random random = new Random();

    public EnvironmentRMI(String name) throws RemoteException {
        super(name);
        new Thread(this::weatherLoop).start();
    }

    // --- IEnvironment Implementation ---
    @Override
    public void assignRiverSection(IRiverSection irs) throws RemoteException {
        synchronized (rivers) {
            rivers.add(irs);
        }
        System.out.println("[" + componentName + "] Monitoring river: " + irs.getName());
    }

    // --- Weather Loop ---
    private void weatherLoop() {
        System.out.println(">>> Starting weather simulation...");
        while (true) {
            try {
                synchronized (rivers) {
                    for (IRiverSection river : rivers) {
                        // Random rain occasionally
                        if (random.nextInt(10) > 7) { // 20% chance of rain
                            int rain = random.nextInt(50) + 10;
                            try {
                                System.out.println("🌧️ Rain " + rain + " on " + river.getName());
                                river.setRainfall(rain);
                            } catch (RemoteException e) {
                                System.err.println("Weather error for river.");
                            }
                        }
                    }
                }
                Thread.sleep(3000); // Weather change every 3 seconds
            } catch (InterruptedException e) { e.printStackTrace(); }
        }
    }

    // --- MAIN ---
    public static void main(String[] args) {
        try {
            // Default name changed to English "Environment1" to match River's lookup
            String name = (args.length > 0) ? args[0] : "Environment1";

            ITailor tailor = BaseComponent.getTailorWithRetry("localhost", 1099);

            EnvironmentRMI env = new EnvironmentRMI(name);
            tailor.register(name, env);
            System.out.println(">>> ENVIRONMENT READY: " + name);

        } catch (Exception e) { e.printStackTrace(); }
    }
}