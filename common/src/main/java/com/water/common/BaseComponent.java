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
        super(); // To kluczowe: eksportuje obiekt RMI
        this.componentName = name;
    }
    // W klasie BaseComponent.java (lub nowej RMIHelper.java)
    public static ITailor getTailorWithRetry(String host, int port) {
        Registry registry = null;
        ITailor tailor = null;

        System.out.println(">>> Szukam Krawca na " + host + ":" + port + "...");

        // Pętla nieskończona (aż znajdzie)
        while (tailor == null) {
            try {
                // 1. Próbujemy pobrać rejestr
                registry = LocateRegistry.getRegistry(host, port);

                // 2. Próbujemy pobrać Krawca
                tailor = (ITailor) registry.lookup("Tailor");

                System.out.println(">>> SUKCES! Połączono z Krawcem.");

            } catch (Exception e) {
                // Jeśli się nie uda, czekamy 1 sekundę i próbujemy znowu
                System.out.println("... Krawiec nie odpowiada. Ponawiam za 1s ...");
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }
            }
        }
        return tailor;
    }


    // Ta metoda spełnia wymóg interfejsu INaming
    @Override
    public String getName() throws RemoteException {
        return componentName;
    }
}