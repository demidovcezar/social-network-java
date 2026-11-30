package controller;

import Service.Service;
import Service.ServiceException;
import domain.Utilizator;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import repository.RepositoryException;
import validators.ValidationException;

/**
 * Controller of the form used to add or modify a user.
 */
public class UtilizatorFormController {
    @FXML private TextField prenumeField;
    @FXML private TextField numeField;
    private Service service;
    private Utilizator utilizator;

    /**
     * Gives the service and the edited user to the form.
     *
     * @param service the service of the application
     * @param utilizator the user to modify, or null when a new user is added
     */
    public void setService(Service service, Utilizator utilizator) {
        this.service = service;
        this.utilizator = utilizator;
        if (utilizator != null) {
            prenumeField.setText(utilizator.getPrenume());
            numeField.setText(utilizator.getNume());
        }
    }

    /**
     * Saves the user from the form and closes it.
     * If the data is not valid, an error message is shown and the form stays open.
     */
    @FXML
    private void onSave() {
        String prenume = prenumeField.getText().trim();
        String nume = numeField.getText().trim();
        try {
            if (utilizator == null) {
                service.adaugaUtilizator(nume, prenume);
            }
            else {
                service.modificaUtilizator(utilizator.getId(), nume, prenume);
            }
        } catch (ValidationException | ServiceException | RepositoryException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
            return;
        }
        close();
    }

    /**
     * Closes the form without saving.
     */
    @FXML
    private void onCancel() {
        close();
    }

    /**
     * Closes the window of the form.
     */
    private void close() {
        ((Stage) prenumeField.getScene().getWindow()).close();
    }

}
