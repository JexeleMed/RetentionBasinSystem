package com.water.common;

import interfaces.INaming;
import interfaces.ITailor;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public abstract class BaseComponent extends UnicastRemoteObject implements INaming {
    protected final String componentName;

    protected BaseComponent(String name) throws RemoteException {
        super(); // Crucial: exports the RMI object
        this.componentName = name;
    }

    // Static helper to find Tailor with retry mechanism
    public static ITailor getTailorWithRetry(String host, int port) {
        Registry registry = null;
        ITailor tailor = null;

        System.out.println(">>> Looking for Tailor at " + host + ":" + port + "...");

        // Infinite loop (retry until found)
        while (tailor == null) {
            try {
                // 1. Try to get registry
                registry = LocateRegistry.getRegistry(host, port);

                // 2. Try to lookup Tailor
                tailor = (ITailor) registry.lookup("Tailor");

                System.out.println(">>> SUCCESS! Connected to Tailor.");

            } catch (Exception e) {
                // On failure, wait 1 second and retry
                System.out.println("... Tailor not responding. Retrying in 1s ...");
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }
            }
        }
        return tailor;
    }

    // Fulfills INaming interface requirement
    @Override
    public String getName() throws RemoteException {
        return componentName;
    }
}