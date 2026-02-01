package com.water.river;

import com.water.common.BaseComponent;
import interfaces.IEnvironment;
import interfaces.IRetensionBasin;
import interfaces.IRiverSection;
import interfaces.ITailor;

import java.rmi.RemoteException;

public class RiverSectionRMI extends BaseComponent implements IRiverSection {

    // Logic (physics and view)
    private final RiverState state;
    private final RiverView view;

    // Neighbor: Basin where we pour water (Downstream)
    private IRetensionBasin downstreamBasin = null;

    public RiverSectionRMI(String name, int delay) throws RemoteException {
        super(name); // RMI registration and naming
        this.state = new RiverState(delay);
        // Note: Ensure RiverView doesn't start a socket server!
        this.view = new RiverView(0); // Port 0 (window title only)
        this.view.setVisible(true);

        // Start simulation
        new Thread(this::simulationLoop).start();
    }

    // ==========================================
    // IRiverSection Implementation
    // ==========================================

    @Override
    public void setRealDischarge(int realDischarge) throws RemoteException {
        // Water inflows from the upstream basin
        state.setRealDischarge(realDischarge);
    }

    @Override
    public void setRainfall(int rainfall) throws RemoteException {
        // Rainfall (e.g., from Environment)
        state.setRainfall(rainfall);
        System.out.println("[" + componentName + "] Raining: " + rainfall);
    }

    @Override
    public void assignRetensionBasin(IRetensionBasin irb) throws RemoteException {
        // Configure river outlet (where water flows)
        this.downstreamBasin = irb;
        String targetName = (irb != null) ? irb.getName() : "NONE";
        System.out.println("[" + componentName + "] Outlet set to: " + targetName);
    }

    // ==========================================
    // Simulation Loop
    // ==========================================
    private void simulationLoop() {
        try {
            while (true) {
                // 1. Physics
                int waterOut = state.tick();

                // 2. View
                view.update(state.getSegmentsSnapshot());

                // 3. Forward water (RMI call)
                if (downstreamBasin != null && waterOut > 0) {
                    try {
                        // Key moment: River tells basin "I am pouring water into you"
                        downstreamBasin.setWaterInflow(waterOut, this);
                    } catch (RemoteException e) {
                        System.err.println("Error pouring water into basin: " + e.getMessage());
                    }
                }
                Thread.sleep(1000); // 1 second simulation step
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    // ==========================================
    // MAIN
    // ==========================================
    public static void main(String[] args) {
        try {
            // Configuration from args: [MyName] [TargetBasinName]
            String myName = (args.length > 0) ? args[0] : "River1";
            String targetBasinName = (args.length > 1) ? args[1] : "Basin1";

            // 1. Tailor (Wait for it to start - using BaseComponent helper)
            ITailor tailor = BaseComponent.getTailorWithRetry("localhost", 1099);

            // 2. Start River
            RiverSectionRMI river = new RiverSectionRMI(myName, 5); // delay=5
            tailor.register(myName, river);
            System.out.println(">>> RIVER READY: " + myName);

            // 3. Look for outlet (Basin) - RETRY LOOP
            // Fixes "Race Condition" in Compound Run
            IRetensionBasin basin = null;
            System.out.println(">>> Looking for outlet: " + targetBasinName + "...");

            while (basin == null) {
                try {
                    basin = (IRetensionBasin) tailor.getRemote(targetBasinName);

                    if (basin != null) {
                        river.assignRetensionBasin(basin);
                        System.out.println(">>> SUCCESS! Connected to basin: " + targetBasinName);
                    } else {
                        System.out.println("... Waiting for " + targetBasinName + " ...");
                        Thread.sleep(1000); // Wait 1s before next attempt
                    }
                } catch (Exception e) {
                    Thread.sleep(1000);
                }
            }

            // 4. (Optional) Register in Environment
            try {
                // Assuming Environment will be named "Environment1" in the English version
                IEnvironment env = (IEnvironment) tailor.getRemote("Environment1");
                if (env != null) {
                    env.assignRiverSection(river);
                    System.out.println(">>> Registered river in Environment.");
                }
            } catch (Exception e) {}

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}