package esi.gestion.model.observer;

/**
 * Observable interface for the Observer pattern.
 * Classes that implement this interface can be observed by Observer objects.
 */
public interface Observable {
    /**
     * Adds an observer to the list of observers.
     *
     * @param observer the observer to add
     */
    void addObserver(Observer observer);

    /**
     * Removes an observer from the list of observers.
     *
     * @param observer the observer to remove
     */
    void removeObserver(Observer observer);

    /**
     * Notifies all registered observers of a change.
     *
     * @param data optional data to pass to observers (can be null)
     */
    void notifyObservers(Object data);
}
