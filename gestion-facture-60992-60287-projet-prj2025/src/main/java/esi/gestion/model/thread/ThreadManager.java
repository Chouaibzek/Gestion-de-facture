package esi.gestion.model.thread;

import esi.gestion.model.observer.Observable;
import esi.gestion.model.observer.Observer;

import java.util.ArrayList;
import java.util.List;

public class ThreadManager implements Observable {
    private List<Observer> observers;
    private List<Thread> threadList;
    private boolean running;

    public ThreadManager() {
        this.observers = new ArrayList<>();
        this.threadList = new ArrayList<>();
        this.running = true;
    }

    /**
     * Exécute une tâche dans un nouveau thread
     */
    public synchronized void executerThread(Runnable runnable) {
        Thread thread = new Thread(() -> {
            synchronized (ThreadManager.class) {
                try {
                    runnable.run();
                } catch (Exception e) {
                    notifyObservers("ERROR:" + e.getMessage());
                }
            }
        });
        thread.setDaemon(true);
        threadList.add(thread);
        thread.start();
    }

    /**
     * Gère les threads (supprime les threads terminés)
     */
    public synchronized void gererThread() {
        List<Thread> threadsToRemove = new ArrayList<>();
        for (Thread thread : threadList) {
            if (!thread.isAlive()) {
                threadsToRemove.add(thread);
            }
        }
        threadList.removeAll(threadsToRemove);
    }

    /**
     * Ajoute un observateur de manière thread-safe
     */
    @Override
    public synchronized void addObserver(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Supprime un observateur de manière thread-safe
     */
    @Override
    public synchronized void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    /**
     * Notifie tous les observateurs de manière thread-safe
     */
    @Override
    public synchronized void notifyObservers(Object data) {
        for (Observer observer : observers) {
            observer.update(this, data);
        }
    }

    /**
     * Arrête tous les threads
     */
    public synchronized void arreter() {
        running = false;
        for (Thread thread : threadList) {
            try {
                thread.interrupt();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}