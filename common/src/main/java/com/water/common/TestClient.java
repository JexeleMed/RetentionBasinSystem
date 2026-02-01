package com.water.common;

import interfaces.IRetensionBasin;
import interfaces.IRiverSection; // <--- WAŻNY NOWY IMPORT
import interfaces.ITailor;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.Remote;

public class TestClient {
    public static void main(String[] args) {
        try {
            // 1. Połączenie z Krawcem
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            ITailor tailor = (ITailor) registry.lookup("Tailor");

            System.out.println("=== ROZPOCZYNAM TESTY SYSTEMU ===");

            // ---------------------------------------------------------
            // TEST 1: ZBIORNIK (To już miałeś)
            // ---------------------------------------------------------
            System.out.println("\n--- 1. TEST ZBIORNIKA ---");
            Remote remoteBasin = tailor.getRemote("Zbiornik1"); // Zmienilem na nazwe ktora uzyles w logach

            if (remoteBasin != null) {
                IRetensionBasin basin = (IRetensionBasin) remoteBasin;
                System.out.println("Znaleziono: " + basin.getName());
                System.out.println("Otwieram zasuwy na 50...");
                basin.setWaterDischarge(50);
            } else {
                System.out.println("(!) Nie znaleziono 'Zbiornik1'. Uruchom RetentionBasinRMI.");
            }

            // ---------------------------------------------------------
            // TEST 2: RZEKA (TO JEST NOWA CZĘŚĆ)
            // ---------------------------------------------------------
            System.out.println("\n--- 2. TEST RZEKI ---");
            // Szukamy obiektu o nazwie "Rzeka1" (taka jest domyślna w RiverSectionRMI)
            Remote remoteRiver = tailor.getRemote("Rzeka1");

            if (remoteRiver != null) {
                // Rzutujemy na interfejs Rzeki
                IRiverSection river = (IRiverSection) remoteRiver;

                System.out.println("Znaleziono: " + river.getName());

                // SYMULACJA: Pada deszcz!
                System.out.println("Symulacja: Wywołuję ulewę (100 jednostek)...");
                river.setRainfall(100);

                System.out.println(">>> Deszcz ustawiony. Spatrz na konsolę Rzeki i Zbiornika!");
            } else {
                System.out.println("(!) Nie znaleziono 'Rzeka1'. Uruchom RiverSectionRMI.");
            }

            System.out.println("\n=== KONIEC TESTÓW ===");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}