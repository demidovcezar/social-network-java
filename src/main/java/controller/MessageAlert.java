package controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

/**
 * Themed message boxes (error, information, confirmation) shared by all the controllers.
 */
public final class MessageAlert {
    private MessageAlert() {
    }

    /**
     * Shows an alert owned by the given window.
     *
     * @param owner the window that owns the alert, or null
     * @param type the kind of alert
     * @param header the title shown in the alert
     * @param text the message
     * @param buttons the buttons of the alert (default if none)
     * @return true if the user pressed YES or OK
     */
    private static boolean show(Window owner, Alert.AlertType type, String header, String text, ButtonType... buttons) {
        Alert alert = new Alert(type, text, buttons);
        alert.setHeaderText(header);
        alert.getDialogPane().getStylesheets().add(MessageAlert.class.getResource("/style.css").toExternalForm());
        if (owner != null) {
            alert.initOwner(owner);
        }
        ButtonType raspuns = alert.showAndWait().orElse(ButtonType.NO);
        return raspuns == ButtonType.YES || raspuns == ButtonType.OK;
    }

    /**
     * Shows an error message.
     *
     * @param owner the window that owns the message, or null
     * @param header the title of the message
     * @param text the description of the error
     */
    public static void showErrorMessage(Window owner, String header, String text) {
        show(owner, Alert.AlertType.ERROR, header, text);
    }

    /**
     * Shows an information message.
     *
     * @param owner the window that owns the message, or null
     * @param header the title of the message
     * @param text the information
     */
    public static void showMessage(Window owner, String header, String text) {
        show(owner, Alert.AlertType.INFORMATION, header, text);
    }

    /**
     * Asks the user to confirm an action.
     *
     * @param owner the window that owns the question, or null
     * @param header the title of the question
     * @param text the question
     * @return true if the user pressed YES
     */
    public static boolean confirm(Window owner, String header, String text) {
        return show(owner, Alert.AlertType.CONFIRMATION, header, text, ButtonType.YES, ButtonType.NO);
    }
}
