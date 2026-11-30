package domain;

import java.time.LocalDateTime;

/**
 * A friend request sent from one user to another.
 * Its status changes once, when the receiver answers the request.
 */
public class CererePrietenie extends Entity<Long> {
    private final Integer from;
    private final Integer to;
    private StatusCerere status;
    private final LocalDateTime date;

    /**
     * Creates a friend request.
     *
     * @param id     the identifier, or null if the request was not saved yet
     * @param from   the id of the user who sends the request
     * @param to     the id of the user who receives the request
     * @param status the current status of the request
     * @param date   the moment the request was sent
     */
    public CererePrietenie(Long id, Integer from, Integer to, StatusCerere status, LocalDateTime date) {
        super(id);
        this.from = from;
        this.to = to;
        this.status = status;
        this.date = date;
    }

    /**
     * Returns the id of the sender.
     *
     * @return the id of the user who sent the request
     */
    public Integer getFrom() {
        return from;
    }

    /**
     * Returns the id of the receiver.
     *
     * @return the id of the user who received the request
     */
    public Integer getTo() {
        return to;
    }

    /**
     * Returns the status of the request.
     *
     * @return PENDING, APPROVED or REJECTED
     */
    public StatusCerere getStatus() {
        return status;
    }

    /**
     * Returns the moment the request was sent.
     *
     * @return the date and time of the request
     */
    public LocalDateTime getDate() {
        return date;
    }

    /**
     * Changes the status of the request.
     *
     * @param status the new status
     */
    public void setStatus(StatusCerere status) {
        this.status = status;
    }
}
