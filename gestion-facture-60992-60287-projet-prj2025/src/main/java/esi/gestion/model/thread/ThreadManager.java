package esi.gestion.model.thread;

import esi.gestion.model.observer.Observable;
import esi.gestion.model.observer.Observer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

public class ThreadManager implements Observable {
    private List<Observer> observers;
    private ExecutorService executorService;

    private static final int MAX_THREADS = 1; // Nombre maximum de threads simultanés

    public ThreadManager() {
        this.observers = new ArrayList<>();

        // Création d'un pool de threads avec une factory personnalisée
        this.executorService = Executors.newFixedThreadPool(MAX_THREADS, new ThreadFactory() {
            private final AtomicInteger threadNumber = new AtomicInteger(1);

            @Override
            public Thread newThread(Runnable r) {
                Thread thread = new Thread(r, "FactureImport-" + threadNumber.getAndIncrement());
                thread.setDaemon(true); // Les threads s'arrêteront quand l'application se termine
                return thread;
            }
        });
    }

    public void executerThread(Runnable runnable) {
        executorService.submit(runnable);
    }

    @Override
    public void addObserver(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(Object data) {
        for (Observer observer : observers) {
            observer.update(this, data);
        }
    }

    public void arreter() {
        executorService.shutdown();
    }
}

