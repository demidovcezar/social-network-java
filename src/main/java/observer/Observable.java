package observer;

/**
 * Subject of the Observer pattern: keeps a list of observers and notifies them when its data changes.
 */
public interface Observable {
    /**
     * Subscribes an observer.
     *
     * @param o the observer to add
     */
    void addObserver(Observer o);

    /**
     * Unsubscribes an observer.
     *
     * @param o the observer to remove
     */
    void removeObserver(Observer o);

    /**
     * Notifies all the subscribed observers.
     */
    void notifyObservers();
}
