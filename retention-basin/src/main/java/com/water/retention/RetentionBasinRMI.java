package com.water.retention;

import com.water.common.BaseComponent;
import interfaces.IControlCenter;
import interfaces.IRetensionBasin;
import interfaces.IRiverSection;
import interfaces.ITailor;

import java.rmi.RemoteException;

public class RetentionBasinRMI extends BaseComponent implements IRetensionBasin {

    private final BasinState state;
    private final BasinView view;
    private IRiverSection outputRiver = null;

    // Flag: Emergency Mode (Pass-through)
    private boolean emergencyMode = false;

    public RetentionBasinRMI(String name, long capacity) throws RemoteException {
        super(name);
        this.state = new BasinState(capacity);
        this.view = new BasinView(capacity, 0);
        this.view.setVisible(true);
        new Thread(this::simulationLoop).start();
    }

    // --- IRetensionBasin Implementation ---

    @Override
    public int getWaterDischarge() throws RemoteException {
        return state.getWaterDischarge();
    }

    @Override
    public long getFillingPercentage() throws RemoteException {
        return state.getFillingPercentage();
    }

    @Override
    public void setWaterDischarge(int waterDischarge) throws RemoteException {
        // Handle special signal
        if (waterDischarge == -1) {
            if (!emergencyMode) {
                System.out.println("[" + componentName + "] !!! EMERGENCY MODE ON (Discharge = Inflow) !!!");
                emergencyMode = true;
            }
        } else {
            if (emergencyMode) {
                System.out.println("[" + componentName + "] Emergency mode disabled.");
                emergencyMode = false;
            }
            System.out.println("[" + componentName + "] Control Center set discharge: " + waterDischarge);
            state.setWaterDischarge(waterDischarge);
        }
    }

    @Override
    public void setWaterInflow(int waterInflow, IRiverSection irs) throws RemoteException {
        state.setWaterInflow(waterInflow);
    }

    @Override
    public void assignRiverSection(IRiverSection irs) throws RemoteException {
        this.outputRiver = irs;
        String targetName = (irs != null) ? irs.getName() : "NONE";
        System.out.println("[" + componentName + "] Output connected (River/Sea): " + targetName);
    }

    // --- Simulation Loop ---
    private void simulationLoop() {
        try {
            while (true) {
                // 1. Emergency Mode Logic
                if (emergencyMode) {
                    int currentInflow = state.getWaterInflow();
                    state.setWaterDischarge(currentInflow);
                }

                // 2. Physics
                int actualOutflow = state.tick();

                // 3. View
                view.update(state.getCurrentVolume(), state.getWaterInflow(), state.getWaterDischarge());

                // 4. RMI - Send water to output
                if (outputRiver != null && actualOutflow > 0) {
                    try {
                        outputRiver.setRealDischarge(actualOutflow);
                    } catch (RemoteException e) {
                        System.err.println("Error sending water: " + e.getMessage());
                    }
                }
                Thread.sleep(1000);
            }
        } catch (InterruptedException e) { e.printStackTrace(); }
    }

    // --- MAIN ---
    public static void main(String[] args) {
        try {
            // Arg 0: Component Name (e.g., "Basin1")
            String myName = (args.length > 0) ? args[0] : "Basin1";

            // Arg 1: Output Name (e.g., "Sea" or "LowlandRiver")
            // Defaulting to "Sea" for direct connection scenario
            String outflowName = (args.length > 1) ? args[1] : "Sea";

            // 1. Connect to Tailor
            ITailor tailor = BaseComponent.getTailorWithRetry("localhost", 1099);

            // 2. Register Self
            RetentionBasinRMI basin = new RetentionBasinRMI(myName, 10000);
            tailor.register(myName, basin);
            System.out.println(">>> BASIN READY: " + myName);

            // 3. Find Control Center
            try {
                // Assuming Control Center will be named "ControlCenter1" in English version
                IControlCenter cc = (IControlCenter) tailor.getRemote("ControlCenter1");
                if (cc != null) {
                    cc.assignRetensionBasin(basin);
                    System.out.println(">>> Assigned to Control Center.");
                }
            } catch (Exception e) {}

            // 4. Find Output (Sea or River)
            IRiverSection outflow = null;
            System.out.println(">>> Looking for output: " + outflowName + "...");

            while (outflow == null) {
                try {
                    // Fetch object (Sea implements IRiverSection, so this works)
                    outflow = (IRiverSection) tailor.getRemote(outflowName);

                    if (outflow != null) {
                        basin.assignRiverSection(outflow);
                        System.out.println(">>> SUCCESS! Water will flow to: " + outflowName);
                    } else {
                        System.out.println("... Waiting for " + outflowName + " ...");
                        Thread.sleep(2000);
                    }
                } catch (Exception e) {
                    Thread.sleep(2000);
                }
            }

        } catch (Exception e) { e.printStackTrace(); }
    }
}