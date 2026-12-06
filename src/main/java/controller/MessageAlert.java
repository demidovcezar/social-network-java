package controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;


public final class MessageAlert {
    private MessageAlert() {
    }

    /**
     * Shows an error message.
     *
     * @param owner the window that owns the message (it is shown above it), or null
     * @param text  the description of the error
     */
    public static void showErrorMessage(Window owner, String text) {
        Alert a = new Alert(Alert.AlertType.ERROR, text);
        a.setHeaderText("Eroare");
        if (owner != null) a.initOwner(owner);
        a.showAndWait();
    }

    /**
     * Shows an information message.
     *
     * @param owner  the window that owns the message (it is shown above it), or null
     * @param header the title shown in the message
     * @param text   the information
     */
    public static void showMessage(Window owner, String header, String text) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, text);
        a.setHeaderText(header);
        if (owner != null) a.initOwner(owner);
        a.showAndWait();
    }

    /**
     * Asks the user to confirm an action.
     *
     * @param owner the window that owns the question (it is shown above it), or null
     * @param text  the question
     * @return true if the user pressed YES, false otherwise (NO or the window was closed)
     */
    public static boolean confirm(Window owner, String text) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.YES, ButtonType.NO);
        if (owner != null) a.initOwner(owner);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
