package validators;

import domain.CererePrietenie;

/**
 * Validates friend requests: all fields must be set and the sender must differ from the receiver.
 */
public class CererePrietenieValidator implements Validator<CererePrietenie> {
    /**
     * Checks the fields of the request.
     *
     * @param t the friend request to validate
     * @throws ValidationException if a field is missing or the sender and the receiver are the same user
     */
    @Override
    public void validate(CererePrietenie t) {
        String erori = "";
        if (t.getFrom() == null || t.getTo() == null)
            erori += "Expeditorul si destinatarul trebuie completati\n";
        else if (t.getFrom().equals(t.getTo()))
            erori += "Nu poti trimite o cerere catre tine insuti\n";
        if (t.getStatus() == null)
            erori += "Statusul lipseste\n";
        if (t.getDate() == null)
            erori += "Data lipseste\n";
        if (!erori.isEmpty()) {
            throw new ValidationException(erori.trim());
        }
    }
}
