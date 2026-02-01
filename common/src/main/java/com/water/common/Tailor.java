package com.water.common;

import interfaces.ITailor;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

public class Tailor implements ITailor {
    // Mapa: Nazwa usługi -> Obiekt zdalny
    private final Map<String, Remote> registeredServices = new HashMap<>();

    // Konstruktor
    public Tailor() {
        super();
    }

    // --- Implementacja interfejsu ITailor ---

    @Override
    public boolean register(String name, Remote r) throws RemoteException {
        registeredServices.put(name, r);
        System.out.println("[Krawiec] ZAREJESTROWANO: " + name);
        return true;
    }

    @Override
    public boolean unregister(String name) throws RemoteException {
        registeredServices.remove(name);
        System.out.println("[Krawiec] WYREJESTROWANO: " + name);
        return true;
    }

    @Override
    public Remote getRemote(String name) throws RemoteException {
        // Logujemy, że ktoś pyta, to pomaga w debugowaniu
        Remote r = registeredServices.get(name);
        System.out.println("[Krawiec] Ktoś szuka '" + name + "' -> " + (r != null ? "ZNALEZIONO" : "BRAK"));
        return r;
    }

    // --- Metoda MAIN (Start serwera) ---
    public static void main(String[] args) {
        try {
            int port = 1099; // Domyślny port
            if (args.length > 0) {
                port = Integer.parseInt(args[0]);
            }

            // 1. Tworzymy instancję
            Tailor tailor = new Tailor();

            // 2. Eksportujemy obiekt (tworzymy stub), żeby był dostępny w sieci
            // Port 0 oznacza, że system dobierze losowy port dla samej komunikacji z obiektem
            ITailor stub = (ITailor) UnicastRemoteObject.exportObject(tailor, 0);

            // 3. Tworzymy rejestr RMI (odpowiednik komendy rmiregistry w terminalu)
            Registry registry = LocateRegistry.createRegistry(port);

            // 4. Rejestrujemy Krawca w rejestrze pod nazwą "Tailor"
            registry.rebind("Tailor", stub);

            System.out.println(">>> KRAWIEC URUCHOMIONY NA PORCIE: " + port);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}