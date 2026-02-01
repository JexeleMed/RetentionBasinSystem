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
    // Map: Service Name -> Remote Object Stub
    private final Map<String, Remote> registeredServices = new HashMap<>();

    public Tailor() {
        super();
    }

    // --- ITailor Implementation ---

    @Override
    public boolean register(String name, Remote r) throws RemoteException {
        registeredServices.put(name, r);
        System.out.println("[Tailor] REGISTERED: " + name);
        return true;
    }

    @Override
    public boolean unregister(String name) throws RemoteException {
        registeredServices.remove(name);
        System.out.println("[Tailor] UNREGISTERED: " + name);
        return true;
    }

    @Override
    public Remote getRemote(String name) throws RemoteException {
        Remote r = registeredServices.get(name);
        System.out.println("[Tailor] Lookup '" + name + "' -> " + (r != null ? "FOUND" : "NOT FOUND"));
        return r;
    }

    // --- MAIN ---
    public static void main(String[] args) {
        try {
            int port = 1099; // Default RMI port
            if (args.length > 0) {
                port = Integer.parseInt(args[0]);
            }

            // 1. Create instance
            Tailor tailor = new Tailor();

            // 2. Export object (create stub)
            // Port 0 lets system choose random port for object communication
            ITailor stub = (ITailor) UnicastRemoteObject.exportObject(tailor, 0);

            // 3. Create RMI registry (programmatic rmiregistry)
            Registry registry = LocateRegistry.createRegistry(port);

            // 4. Register Tailor in the registry
            registry.rebind("Tailor", stub);

            System.out.println(">>> TAILOR RUNNING ON PORT: " + port);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}