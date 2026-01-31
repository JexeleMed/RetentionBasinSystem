package com.water.control;

import com.water.common.MessageHandler;
import com.water.common.NetworkClient;
import com.water.common.Protocol;
import com.water.common.SimpleServer;

import java.util.ArrayList;
import java.util.List;

class BasinClient {
    String host;
    int port;

    public BasinClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    @Override
    public String toString() {
        return host + ":" + port;
    }
}

public class ControlCenterApp {

    private static final List<BasinClient> registeredBasins = new ArrayList<>();

    // Config
    private static final int MY_PORT = 6060;

    // Control
    private static final int ALARM_LEVEL_HIGH = 80; // %
    private static final int ALARM_LEVEL_LOW = 20;  // %
    private static final int EMERGENCY_DISCHARGE = 600; // Emergency open
    private static final int NORMAL_DISCHARGE = 0;      // Closed gates

    public static void main(String[] args) {

        // 1. Define Handler
        MessageHandler handler = (message) -> {
            String[] parts = message.split(Protocol.SEPARATOR);
            String command = parts[0];

            try {
                switch (command) {

                    // Protocol: arb:port,host
                    case Protocol.ASSIGN_RETENTION_BASIN:
                        if (parts.length < 2) return "ERROR: Missing args";
                        String[] argsList = parts[1].split(Protocol.ARG_SEPARATOR);

                        int bPort = Integer.parseInt(argsList[0]);
                        String bHost = argsList[1];

                        synchronized (registeredBasins) {
                            registeredBasins.add(new BasinClient(bHost, bPort));
                        }

                        System.out.println("[Control] Registered new Basin: " + bHost + ":" + bPort);
                        return "OK";

                    default:
                        return "ERROR: Unknown command";
                }
            } catch (Exception e) {
                return "ERROR: " + e.getMessage();
            }
        };

        // 2. Start server
        SimpleServer server = new SimpleServer(MY_PORT, handler);
        new Thread(server).start();
        System.out.println("Control Center running on port " + MY_PORT);
        System.out.println("Waiting for basins to be assigned...");

        // 3. Monitoring Loop
        try {
            while (true) {
                Thread.sleep(2000);

                synchronized (registeredBasins) {
                    if (registeredBasins.isEmpty()) {
                        continue;
                    }

                    for (BasinClient basin : registeredBasins) {
                        monitorAndControl(basin);
                    }
                }
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private static void monitorAndControl(BasinClient basin) {
        // A. Read level
        String response = NetworkClient.sendRequest(
                basin.host,
                basin.port,
                Protocol.GET_FILLING_PERCENTAGE
        );

        if (response != null && !response.startsWith("ERROR")) {
            try {
                long percentage = Long.parseLong(response);
                // System.out.println("[Control -> " + basin + "] Level: " + percentage + "%");

                // B. Control
                if (percentage > ALARM_LEVEL_HIGH) {
                    System.out.println("[Control -> " + basin + "] ALARM! Level " + percentage + "% > " + ALARM_LEVEL_HIGH + "%. Opening gates!");
                    sendDischargeCommand(basin, EMERGENCY_DISCHARGE);
                }
                else if (percentage < ALARM_LEVEL_LOW) {
                    System.out.println("[Control -> " + basin + "] DROUGHT! Level " + percentage + "% < " + ALARM_LEVEL_LOW + "%. Closing gates.");
                    sendDischargeCommand(basin, NORMAL_DISCHARGE);
                }

            } catch (NumberFormatException e) {
                System.err.println("[Control] Invalid data from basin " + basin + ": " + response);
            }
        } else {
            System.err.println("[Control] Failed to contact Basin at " + basin);
        }
    }

    private static void sendDischargeCommand(BasinClient basin, int amount) {
        String payload = Protocol.createMessage(Protocol.SET_WATER_DISCHARGE, amount);
        NetworkClient.sendRequest(basin.host, basin.port, payload);
    }
}