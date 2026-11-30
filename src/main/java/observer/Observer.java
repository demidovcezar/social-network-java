package observer;

/**
 * Observer of the Observer pattern: it is notified when the observed data changes.
 */
public interface Observer {
    /**
     * Called by the observable after its data has changed.
     */
    void update();
}
