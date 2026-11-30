package controller;

import Service.Service;
import Service.ServiceException;
import domain.Utilizator;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import observer.Observer;
import repository.RepositoryException;
import util.paging.Page;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller of the main window: shows the users in a table, page by page.
 * It observes the service and reloads the page after every change of the data.
 */
public class UtilizatorController implements Observer {
    @FXML private TableView<Utilizator> utilizatorTable;
    @FXML private TableColumn<Utilizator, Integer> idColumn;
    @FXML private TableColumn<Utilizator, String> prenumeColumn;
    @FXML private TableColumn<Utilizator, String> numeColumn;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button cereriButton;
    @FXML private Button previousButton;
    @FXML private Button nextButton;
    @FXML private Label pageLabel;

    private Service service;
    private int pageSize;
    private int pageNumber = 0;
    private int totalPages = 1;

    /**
     * Called by JavaFX after the FXML is loaded: links the columns to the fields of Utilizator
     * and disables the update and delete buttons while no user is selected.
     */
    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        prenumeColumn.setCellValueFactory(new PropertyValueFactory<>("prenume"));
        numeColumn.setCellValueFactory(new PropertyValueFactory<>("nume"));
        var nimicSelectat = utilizatorTable.getSelectionModel().selectedItemProperty().isNull();
        updateButton.disableProperty().bind(nimicSelectat);
        deleteButton.disableProperty().bind(nimicSelectat);
        cereriButton.disableProperty().bind(nimicSelectat);
    }

    /**
     * Gives the service to the controller, subscribes to its changes and loads the first page.
     *
     * @param service the service of the application
     * @param pageSize the number of users shown on a page
     */
    public void setService(Service service, int pageSize) {
        this.service = service;
        this.pageSize = pageSize;
        service.addObserver(this);
        loadPage();
    }

    /**
     * Reloads the current page after the data has changed.
     */
    @Override
    public void update() {
        loadPage();
    }

    /**
     * Reads the current page from the service and shows it in the table.
     * If the current page no longer exists (e.g. after a delete), the last page is shown.
     */
    private void loadPage() {
        Page<Utilizator> pagina = service.utilizatoriPePagina(pageNumber, pageSize);
        totalPages = Math.max(1, (pagina.getTotalNumberOfElements() + pageSize - 1) / pageSize);
        if (pageNumber >= totalPages) {
            pageNumber = totalPages - 1;
            pagina = service.utilizatoriPePagina(pageNumber, pageSize);
        }
        List<Utilizator> utilizatori = new ArrayList<>();
        pagina.getElementsOnPage().forEach(utilizatori::add);
        utilizatorTable.setItems(FXCollections.observableArrayList(utilizatori));
        pageLabel.setText("Pagina " + (pageNumber + 1) + " din " + totalPages);
        previousButton.setDisable(pageNumber == 0);
        nextButton.setDisable(pageNumber >= totalPages - 1);
    }

    /**
     * Opens the form for adding a user.
     */
    @FXML
    private void onAdd() {
        openForm(null, "Adauga utilizator");
    }

    /**
     * Opens the form for modifying the selected user.
     */
    @FXML
    private void onUpdate() {
        Utilizator selectat = utilizatorTable.getSelectionModel().getSelectedItem();
        if (selectat != null) {
            openForm(selectat, "Modifica utilizator");
        }
    }

    /**
     * Deletes the selected user, after confirmation.
     */
    @FXML
    private void onDelete() {
        Utilizator selectat = utilizatorTable.getSelectionModel().getSelectedItem();
        if (selectat == null) {
            return;
        }
        Stage fereastra = (Stage) utilizatorTable.getScene().getWindow();
        if (!MessageAlert.confirm(fereastra, "Stergere utilizator",
                "Stergi utilizatorul " + selectat.getPrenume() + " " + selectat.getNume()
                        + " (id " + selectat.getId() + ")?")) {
            return;
        }
        try {
            service.stergeUtilizator(selectat.getId());
        } catch (ServiceException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(fereastra, "Stergere esuata", e.getMessage());
        }
    }

    /**
     * Opens the window with the friends and the friend requests of the selected user,
     * who becomes the current user. The window is not modal, so several can stay open.
     */
    @FXML
    private void onCereri() {
        Utilizator selectat = utilizatorTable.getSelectionModel().getSelectedItem();
        if (selectat == null) {
            return;
        }
        Stage fereastra = (Stage) utilizatorTable.getScene().getWindow();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cereri-view.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            CereriController controller = loader.getController();
            controller.setService(service, selectat, pageSize);
            dialog.setOnHidden(e -> controller.close());
            dialog.initOwner(fereastra);
            dialog.setTitle("Prieteni si cereri");
            dialog.show();
        } catch (IOException e) {
            MessageAlert.showErrorMessage(fereastra, "Eroare", "Nu pot deschide fereastra: " + e.getMessage());
        }
    }

    /**
     * Opens the form in a new window that blocks the main window until it is closed.
     *
     * @param utilizator the user to modify, or null to add a new one
     * @param titlu the title of the window
     */
    private void openForm(Utilizator utilizator, String titlu) {
        Stage fereastra = (Stage) utilizatorTable.getScene().getWindow();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/utilizator-form-view.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            UtilizatorFormController controller = loader.getController();
            controller.setService(service, utilizator);
            dialog.initOwner(fereastra);
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.setTitle(titlu);
            dialog.setResizable(false);
            dialog.showAndWait();
        } catch (IOException e) {
            MessageAlert.showErrorMessage(fereastra, "Eroare", "Nu pot deschide formularul: " + e.getMessage());
        }
    }

    /**
     * Goes to the previous page.
     */
    @FXML
    private void onPrevious() {
        if (pageNumber > 0) {
            pageNumber--;
            loadPage();
        }
    }

    /**
     * Goes to the next page.
     */
    @FXML
    private void onNext() {
        if (pageNumber < totalPages - 1) {
            pageNumber++;
            loadPage();
        }
    }
}
