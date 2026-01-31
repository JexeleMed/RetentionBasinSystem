package com.water.environment;

import com.water.common.NetworkClient;
import com.water.common.Protocol;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WeatherSimulator implements Runnable {

    private static class RiverClient {
        String host;
        int port;

        public RiverClient(String host, int port) {
            this.host = host;
            this.port = port;
        }
    }

    // Registered rivers
    private final List<RiverClient> registeredRivers = new ArrayList<>();
    private final Random random = new Random();
    private boolean running = true;

    /**
     * Register new river section.
     */
    public synchronized void registerRiver(String host, int port) {
        registeredRivers.add(new RiverClient(host, port));
        System.out.println("[Weather] Registered river at " + host + ":" + port);
    }

    /**
     * Main simulation loop (rainfall generation).
     */
    @Override
    public void run() {
        System.out.println("[Weather] Simulation started. Waiting for rivers...");
        try {
            while (running) {
                Thread.sleep(3000);
                int rain = random.nextInt(21);

                sendRainfallToRivers(rain);
            }
        } catch (InterruptedException e) {
            System.out.println("[Weather] Simulation stopped.");
        }
    }

    private synchronized void sendRainfallToRivers(int rain) {
        if (registeredRivers.isEmpty()) {
            System.out.println("[Weather] Sun is shining... (No rivers registered)");
            return;
        }

        System.out.println("[Weather] It's raining! Intensity: " + rain);

        // Send rain
        for (RiverClient river : registeredRivers) {
            // Protocol: setRainfall(value)
            String payload = Protocol.createMessage(Protocol.SET_RAINFALL, rain);
            NetworkClient.sendRequest(river.host, river.port, payload);
        }
    }
}