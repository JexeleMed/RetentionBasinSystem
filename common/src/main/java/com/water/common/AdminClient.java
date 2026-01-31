package com.water.common;

import com.water.common.NetworkClient;
import com.water.common.Protocol;

import java.util.Scanner;

public class AdminClient {

    // Host
    private static final String HOST = "localhost";

    // Ports
    private static final int PORT_BASIN = 8080;
    private static final int PORT_RIVER = 9090;
    private static final int PORT_CONTROL = 6060;
    private static final int PORT_ENV = 7070;
    private static final int PORT_SEA = 5050;

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   WATER SYSTEM ADMIN CONSOLE v1.0       ");
        System.out.println("=========================================");

        boolean running = true;
        while (running) {
            System.out.println("\n--- MAIN MENU: SELECT TARGET ---");
            System.out.println("1. Retention Basin   [8080]");
            System.out.println("2. River Section     [9090]");
            System.out.println("3. Control Center    [6060]");
            System.out.println("4. Environment       [7070]");
            System.out.println("5. Sea               [5050]");
            System.out.println("0. EXIT");
            System.out.print("> ");

            int choice = readInt();

            switch (choice) {
                case 1:
                    menuBasin();
                    break;
                case 2:
                    menuRiver();
                    break;
                case 3:
                    menuControl();
                    break;
                case 4:
                    menuEnvironment();
                    break;
                case 5:
                    menuSea();
                    break;
                case 0:
                    running = false;
                    System.out.println("Bye!");
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    // --- SUB-MENUS ---

    private static void menuBasin() {
        System.out.println("\n--- CONNECTED TO: BASIN (8080) ---");
        boolean back = false;
        while (!back) {
            System.out.println("1. Get Status (Fill % & Discharge)");
            System.out.println("2. Set Discharge");
            System.out.println("3. Set Inflow");
            System.out.println("4. Send RAW command");
            System.out.println("0. Back to Main Menu");
            System.out.print("BASIN > ");

            int choice = readInt();
            switch (choice) {
                case 1:
                    send(PORT_BASIN, Protocol.GET_FILLING_PERCENTAGE);
                    send(PORT_BASIN, Protocol.GET_WATER_DISCHARGE);
                    break;
                case 2:
                    System.out.print("Enter discharge value: ");
                    int val = readInt();
                    send(PORT_BASIN, Protocol.createMessage(Protocol.SET_WATER_DISCHARGE, val));
                    break;
                case 3:
                    System.out.print("Enter inflow value: ");
                    int inf = readInt();
                    send(PORT_BASIN, Protocol.createMessage(Protocol.SET_WATER_INFLOW, inf + ",0"));
                    break;
                case 4:
                    sendRaw(PORT_BASIN);
                    break;
                case 0:
                    back = true;
                    break;
            }
        }
    }

    private static void menuRiver() {
        System.out.println("\n--- CONNECTED TO: RIVER (9090) ---");
        boolean back = false;
        while (!back) {
            System.out.println("1. Set Rainfall");
            System.out.println("2. Set Real Discharge");
            System.out.println("3. Configure Output");
            System.out.println("4. Send RAW command");
            System.out.println("0. Back to Main Menu");
            System.out.print("RIVER > ");

            int choice = readInt();
            switch (choice) {
                case 1:
                    System.out.print("Rain intensity: ");
                    int rain = readInt();
                    send(PORT_RIVER, Protocol.createMessage(Protocol.SET_RAINFALL, rain));
                    break;
                case 2:
                    System.out.print("Inflow from Upstream: ");
                    int flow = readInt();
                    send(PORT_RIVER, Protocol.createMessage(Protocol.SET_REAL_DISCHARGE, flow));
                    break;
                case 3:
                    System.out.print("Target Port (e.g. 5050 for Sea): ");
                    int port = readInt();
                    send(PORT_RIVER, Protocol.createMessage(Protocol.ASSIGN_RETENTION_BASIN, port + ",localhost"));
                    break;
                case 4:
                    sendRaw(PORT_RIVER);
                    break;
                case 0:
                    back = true;
                    break;
            }
        }
    }

    private static void menuControl() {
        System.out.println("\n--- CONNECTED TO: CONTROL CENTER (6060) ---");
        boolean back = false;
        while (!back) {
            System.out.println("1. Register Basin (Manual Config)");
            System.out.println("2. Send RAW command");
            System.out.println("0. Back to Main Menu");
            System.out.print("CONTROL > ");

            int choice = readInt();
            switch (choice) {
                case 1:
                    System.out.print("Basin Port (e.g. 8080): ");
                    int port = readInt();
                    send(PORT_CONTROL, Protocol.createMessage(Protocol.ASSIGN_RETENTION_BASIN, port + ",localhost"));
                    break;
                case 2:
                    sendRaw(PORT_CONTROL);
                    break;
                case 0:
                    back = true;
                    break;
            }
        }
    }

    private static void menuEnvironment() {
        System.out.println("\n--- CONNECTED TO: ENVIRONMENT (7070) ---");
        boolean back = false;
        while (!back) {
            System.out.println("1. Register River (Manual Config)");
            System.out.println("2. Send RAW command");
            System.out.println("0. Back to Main Menu");
            System.out.print("ENV > ");

            int choice = readInt();
            switch (choice) {
                case 1:
                    System.out.print("River Port (e.g. 9090): ");
                    int port = readInt();
                    send(PORT_ENV, Protocol.createMessage(Protocol.ASSIGN_RIVER_SECTION, port + ",localhost"));
                    break;
                case 2:
                    sendRaw(PORT_ENV);
                    break;
                case 0:
                    back = true;
                    break;
            }
        }
    }

    private static void menuSea() {
        System.out.println("\n--- CONNECTED TO: SEA (5050) ---");
        boolean back = false;
        while (!back) {
            System.out.println("1. Add Water (Manual Swell)");
            System.out.println("2. Send RAW command");
            System.out.println("0. Back to Main Menu");
            System.out.print("SEA > ");

            int choice = readInt();
            switch (choice) {
                case 1:
                    System.out.print("Amount: ");
                    int val = readInt();
                    send(PORT_SEA, Protocol.createMessage(Protocol.SET_REAL_DISCHARGE, val));
                    break;
                case 2:
                    sendRaw(PORT_SEA);
                    break;
                case 0:
                    back = true;
                    break;
            }
        }
    }

    // --- HELPERS ---

    private static void send(int port, String message) {
        System.out.println("[SENDing] -> localhost:" + port + " : " + message);
        String response = NetworkClient.sendRequest(HOST, port, message);
        System.out.println("[RECEIVed] <- " + response);
    }

    private static void sendRaw(int port) {
        System.out.print("Type command (e.g. swd:500): ");
        String cmd = scanner.nextLine();
        if (!cmd.trim().isEmpty()) {
            send(port, cmd);
        }
    }

    private static int readInt() {
        try {
            String line = scanner.nextLine();
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}