package com.water.river;

import com.water.common.MessageHandler;
import com.water.common.NetworkClient;
import com.water.common.Protocol;
import com.water.common.SimpleServer;

public class RiverSectionApp {

    // --- CONFIGURATION ---
    private static final int MY_PORT = 9090;
    private static final int DELAY = 5;

    // 1. Upstream Basin (INPUT - Where water comes FROM)
    private static final String UPSTREAM_BASIN_HOST = "localhost";
    private static final int UPSTREAM_BASIN_PORT = 8080;

    // 2. Downstream Basin (OUTPUT - Where water goes TO)
    private static String downstreamHost = "localhost";
    private static int downstreamPort = 8080;

    // 3. Environment
    private static final String ENV_HOST = "localhost";
    private static final int ENV_PORT = 7070;


    public static void main(String[] args) {
        System.out.println("Initializing River Section...");

        RiverState state = new RiverState(DELAY);
        RiverView view = new RiverView(MY_PORT);

        // 1. Define Message Handler
        MessageHandler handler = (message) -> {
            String[] parts = message.split(Protocol.SEPARATOR);
            String command = parts[0];

            try {
                switch (command) {
                    case Protocol.SET_RAINFALL:
                        if (parts.length < 2) return "ERROR";
                        state.setRainfall(Integer.parseInt(parts[1]));
                        return "OK";

                    case Protocol.SET_REAL_DISCHARGE:
                        if (parts.length < 2) return "ERROR";
                        state.setRealDischarge(Integer.parseInt(parts[1]));
                        return "OK";

                    case Protocol.ASSIGN_RETENTION_BASIN:
                        if (parts.length < 2) return "ERROR";
                        String[] argsList = parts[1].split(Protocol.ARG_SEPARATOR);
                        downstreamPort = Integer.parseInt(argsList[0]);
                        downstreamHost = argsList[1];
                        System.out.println("[Config] Output Basin assigned: " + downstreamHost + ":" + downstreamPort);
                        return "OK";

                    default:
                        return "ERROR: Unknown command";
                }
            } catch (Exception e) {
                return "ERROR: " + e.getMessage();
            }
        };

        // 2. Start Server
        SimpleServer server = new SimpleServer(MY_PORT, handler);
        new Thread(server).start();
        System.out.println("River Section running on port " + MY_PORT);

        // --- AUTO-CONFIG (ROBUST RETRY LOGIC) ---
        // A. Environment
        System.out.println("[Auto-Config] Connecting to Environment (" + ENV_PORT + ")...");
        boolean connectedEnv = false;
        while (!connectedEnv) {
            String msg = Protocol.createMessage(Protocol.ASSIGN_RIVER_SECTION, MY_PORT, "localhost");
            String resp = NetworkClient.sendRequest(ENV_HOST, ENV_PORT, msg);

            if ("OK".equals(resp)) {
                System.out.println("[Auto-Config] SUCCESS! Registered with Environment.");
                connectedEnv = true;
            } else {
                System.out.println("[Auto-Config] Environment not ready. Retrying in 2s...");
                try { Thread.sleep(2000); } catch (InterruptedException e) {}
            }
        }

//        // B. Upstream Basin
//        System.out.println("[Auto-Config] Connecting to Upstream Basin (" + UPSTREAM_BASIN_PORT + ")...");
//        boolean connectedBasin = false;
//        while (!connectedBasin) {
//            String msg = Protocol.createMessage(Protocol.ASSIGN_RIVER_SECTION, MY_PORT, "localhost");
//            String resp = NetworkClient.sendRequest(UPSTREAM_BASIN_HOST, UPSTREAM_BASIN_PORT, msg);
//
//            if ("OK".equals(resp)) {
//                System.out.println("[Auto-Config] SUCCESS! Connected to Upstream Basin.");
//                connectedBasin = true;
//            } else {
//                System.out.println("[Auto-Config] Basin not ready. Retrying in 2s...");
//                try { Thread.sleep(2000); } catch (InterruptedException e) {}
//            }
//        }

        System.out.println("[Auto-Config] ALL SYSTEMS CONNECTED. Starting Simulation.");
        // ----------------------------------------
        // ------------------------------

        // 3. Simulation Loop
        try {
            while (true) {
                int waterOut = state.tick();

                view.update(state.getSegmentsSnapshot());

                if (waterOut > 0) {
                    if (downstreamHost != null && downstreamPort != 0) {
                        String payload = Protocol.createMessage(
                                Protocol.SET_WATER_INFLOW,
                                waterOut + "," + MY_PORT
                        );

                        NetworkClient.sendRequest(downstreamHost, downstreamPort, payload);
                        System.out.println("[River] Flowing " + waterOut + " m3 -> Downstream Basin");
                    } else {
                        System.out.println("[River] Water spilled (No downstream basin)");
                    }
                }

                Thread.sleep(1000);
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}