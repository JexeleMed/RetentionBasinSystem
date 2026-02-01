package com.water.common;

import interfaces.*;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Scanner;

public class AdminClientRMI {

    private static final Scanner scanner = new Scanner(System.in);
    private static ITailor tailor;

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   RMI WATER SYSTEM ADMIN CONSOLE v2.0   ");
        System.out.println("=========================================");

        // 1. Connect to Tailor
        tailor = BaseComponent.getTailorWithRetry("localhost", 1099);

        boolean running = true;
        while (running) {
            System.out.println("\n--- MAIN MENU: SELECT TARGET ---");
            System.out.println("1. Retention Basin   (e.g. Basin1)");
            System.out.println("2. River Section     (e.g. River1)");
            System.out.println("3. Control Center    (e.g. ControlCenter1)");
            System.out.println("4. Environment       (e.g. Environment1)");
            System.out.println("5. Sea               (e.g. Sea)");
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
        String name = readString("Enter Basin Name [default: Basin1]: ", "Basin1");
        IRetensionBasin basin = (IRetensionBasin) lookup(name);
        if (basin == null) return;

        boolean back = false;
        while (!back) {
            System.out.println("\n--- CONTROLLING: " + name + " ---");
            System.out.println("1. Check Status (Fill % & Discharge)");
            System.out.println("2. Force Discharge (Set Valve)");
            System.out.println("3. Connect Output (Assign River/Sea)");
            System.out.println("0. Back");
            System.out.print("BASIN > ");

            int choice = readInt();
            try {
                switch (choice) {
                    case 1:
                        System.out.println(" -> Fill Percentage: " + basin.getFillingPercentage() + "%");
                        System.out.println(" -> Current Discharge: " + basin.getWaterDischarge() + " m3/s");
                        break;
                    case 2:
                        System.out.print("Value (-1 for Emergency, 0-1000): ");
                        int val = readInt();
                        basin.setWaterDischarge(val);
                        System.out.println(" -> Command sent.");
                        break;
                    case 3:
                        String targetName = readString("Target Name (e.g. River1 or Sea): ", "Sea");
                        IRiverSection target = (IRiverSection) lookup(targetName);
                        if (target != null) {
                            basin.assignRiverSection(target);
                            System.out.println(" -> Connected to " + targetName);
                        }
                        break;
                    case 0:
                        back = true;
                        break;
                }
            } catch (RemoteException e) {
                System.err.println("Connection error: " + e.getMessage());
                back = true;
            }
        }
    }

    private static void menuRiver() {
        String name = readString("Enter River Name [default: River1]: ", "River1");
        IRiverSection river = (IRiverSection) lookup(name);
        if (river == null) return;

        boolean back = false;
        while (!back) {
            System.out.println("\n--- CONTROLLING: " + name + " ---");
            System.out.println("1. Simulate Rain");
            System.out.println("2. Connect Output (Assign Basin/Sea)");
            System.out.println("0. Back");
            System.out.print("RIVER > ");

            int choice = readInt();
            try {
                switch (choice) {
                    case 1:
                        System.out.print("Rain intensity: ");
                        int rain = readInt();
                        river.setRainfall(rain);
                        System.out.println(" -> Rain started.");
                        break;
                    case 2:
                        String targetName = readString("Target Name (e.g. Basin1 or Sea): ", "Basin1");
                        IRetensionBasin target = (IRetensionBasin) lookup(targetName);
                        if (target != null) {
                            river.assignRetensionBasin(target);
                            System.out.println(" -> Connected to " + targetName);
                        }
                        break;
                    case 0:
                        back = true;
                        break;
                }
            } catch (RemoteException e) {
                System.err.println("Connection error: " + e.getMessage());
                back = true;
            }
        }
    }

    private static void menuControl() {
        String name = readString("Enter Control Center Name [default: ControlCenter1]: ", "ControlCenter1");
        IControlCenter cc = (IControlCenter) lookup(name);
        if (cc == null) return;

        boolean back = false;
        while (!back) {
            System.out.println("\n--- CONTROLLING: " + name + " ---");
            System.out.println("1. Manually Assign Basin");
            System.out.println("0. Back");
            System.out.print("CONTROL > ");

            int choice = readInt();
            try {
                switch (choice) {
                    case 1:
                        String targetName = readString("Basin Name (e.g. Basin1): ", "Basin1");
                        IRetensionBasin target = (IRetensionBasin) lookup(targetName);
                        if (target != null) {
                            cc.assignRetensionBasin(target);
                            System.out.println(" -> Basin assigned to Control Center.");
                        }
                        break;
                    case 0:
                        back = true;
                        break;
                }
            } catch (RemoteException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }

    private static void menuEnvironment() {
        String name = readString("Enter Environment Name [default: Environment1]: ", "Environment1");
        IEnvironment env = (IEnvironment) lookup(name);
        if (env == null) return;

        boolean back = false;
        while (!back) {
            System.out.println("\n--- CONTROLLING: " + name + " ---");
            System.out.println("1. Manually Register River");
            System.out.println("0. Back");
            System.out.print("ENV > ");

            int choice = readInt();
            try {
                switch (choice) {
                    case 1:
                        String targetName = readString("River Name (e.g. River1): ", "River1");
                        IRiverSection target = (IRiverSection) lookup(targetName);
                        if (target != null) {
                            env.assignRiverSection(target);
                            System.out.println(" -> River registered in Environment.");
                        }
                        break;
                    case 0:
                        back = true;
                        break;
                }
            } catch (RemoteException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }

    private static void menuSea() {
        String name = readString("Enter Sea Name [default: Sea]: ", "Sea");
        // Sea implements IRiverSection (it accepts water), so we use that interface to test flow
        IRiverSection sea = (IRiverSection) lookup(name);
        if (sea == null) return;

        boolean back = false;
        while (!back) {
            System.out.println("\n--- CONTROLLING: " + name + " ---");
            System.out.println("1. Simulate Inflow (Add Water)");
            System.out.println("0. Back");
            System.out.print("SEA > ");

            int choice = readInt();
            try {
                switch (choice) {
                    case 1:
                        System.out.print("Amount to add: ");
                        int val = readInt();
                        sea.setRealDischarge(val);
                        System.out.println(" -> Water added to Sea.");
                        break;
                    case 0:
                        back = true;
                        break;
                }
            } catch (RemoteException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }

    // --- HELPERS ---

    private static Remote lookup(String name) {
        try {
            Remote r = tailor.getRemote(name);
            if (r == null) {
                System.out.println("(!) Object '" + name + "' not found in Tailor registry.");
                return null;
            }
            return r;
        } catch (RemoteException e) {
            System.err.println("Tailor communication error.");
            return null;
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

    private static String readString(String prompt, String defaultValue) {
        System.out.print(prompt);
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) {
            return defaultValue;
        }
        return line;
    }
}