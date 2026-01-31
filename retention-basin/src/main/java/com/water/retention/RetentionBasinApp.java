package com.water.retention;

import com.water.common.MessageHandler;
import com.water.common.NetworkClient;
import com.water.common.Protocol;
import com.water.common.SimpleServer;

public class RetentionBasinApp {

    // --- CONFIGURATION ---
    private static final int MY_PORT = 8080;
    // Default capacity
    private static final long DEFAULT_CAPACITY = 1000;

    // Downstream connection
    private static String downstreamHost = "localhost";
    private static int downstreamPort = 5050;

    public static void main(String[] args) {
        System.out.println("Initializing Retention Basin System...");

        // 1. Parameterization: Capacity
        long maxCapacity = DEFAULT_CAPACITY;
        if (args.length > 0) {
            try {
                maxCapacity = Long.parseLong(args[0]);
                System.out.println("Configured Capacity from args: " + maxCapacity);
            } catch (NumberFormatException e) {
                System.err.println("Invalid capacity arg, using default: " + DEFAULT_CAPACITY);
            }
        }

        // 2. Initialize State & View with the SAME capacity
        BasinState state = new BasinState(maxCapacity);
        BasinView view = new BasinView(maxCapacity, MY_PORT);

        // 3. Define Network Logic
        MessageHandler handler = (message) -> {
            if (message == null || message.trim().isEmpty()) return "ERROR: Empty";

            String[] parts = message.split(Protocol.SEPARATOR);
            String command = parts[0];

            try {
                switch (command) {
                    // --- Getters ---
                    case Protocol.GET_FILLING_PERCENTAGE:
                        return String.valueOf(state.getFillingPercentage());
                    case Protocol.GET_WATER_DISCHARGE:
                        return String.valueOf(state.getWaterDischarge());

                    // --- Setters ---
                    case Protocol.SET_WATER_DISCHARGE:
                        if (parts.length < 2) return "ERROR: No value";
                        state.setWaterDischarge(Integer.parseInt(parts[1]));
                        return "OK";

                    case Protocol.SET_WATER_INFLOW:
                        if (parts.length < 2) return "ERROR: No value";
                        String[] inflowArgs = parts[1].split(Protocol.ARG_SEPARATOR);
                        state.setWaterInflow(Integer.parseInt(inflowArgs[0]));
                        return "OK";

                    // --- Configuration ---
                    case Protocol.ASSIGN_RIVER_SECTION:
                        if (parts.length < 2) return "ERROR: Missing args";
                        String[] configArgs = parts[1].split(Protocol.ARG_SEPARATOR);
                        downstreamPort = Integer.parseInt(configArgs[0]);
                        downstreamHost = configArgs[1];
                        System.out.println("[Config] Output River assigned: " + downstreamHost + ":" + downstreamPort);
                        return "OK";

                    default:
                        return "ERROR: Unknown command";
                }
            } catch (Exception e) {
                e.printStackTrace();
                return "ERROR: " + e.getMessage();
            }
        };

        // 4. Start Server
        SimpleServer server = new SimpleServer(MY_PORT, handler);
        new Thread(server).start();

        System.out.println("Server listening on port " + MY_PORT + " | Capacity: " + maxCapacity);
        System.out.println("Starting Simulation Loop...");

        // --- Register with Control Center ---
        try { Thread.sleep(1000); } catch (InterruptedException e) {}
        System.out.println("[Auto-Config] Registering with Control Center...");
        String ctrlMsg = Protocol.createMessage(Protocol.ASSIGN_RETENTION_BASIN, MY_PORT, "localhost");
        NetworkClient.sendRequest("localhost", 6060, ctrlMsg);
        // -------------------------------------------------


// 5. The Simulation Loop
        try {
            while (true) {
                int actualOutflow = state.tick();

                view.update(state.getCurrentVolume(), state.getWaterInflow(), state.getWaterDischarge());

                if (downstreamHost != null && downstreamPort != 0 && actualOutflow > 0) {

                    String payload = Protocol.createMessage(Protocol.SET_REAL_DISCHARGE, actualOutflow);
                    NetworkClient.sendRequest(downstreamHost, downstreamPort, payload);

                    System.out.println("Discharged: " + actualOutflow + " m3");
                }

                Thread.sleep(1000);
            }
        } catch (InterruptedException e) {
            System.err.println("Simulation interrupted: " + e.getMessage());
        }
    }
}