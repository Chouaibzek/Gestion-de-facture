package esi.gestion.model.observer;

/**
 * Observer interface for the Observer pattern.
 * Classes that implement this interface will be notified of changes in Observable objects.
 */
public interface Observer {
            /**
         * This method is called when an Observable object is updated.
         *
         * @param observable the Observable object that was updated
         * @param data optional data passed from the Observable (can be null)
         */
        void update(Observable observable, Object data);
}
