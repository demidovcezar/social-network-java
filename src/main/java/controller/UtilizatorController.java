package controller;

import Service.Service;
import Service.ServiceException;
import domain.Utilizator;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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
 */
public class UtilizatorController implements Observer {
    @FXML private TableView<Utilizator> utilizatorTable;
    @FXML private TableColumn<Utilizator, Integer> idColumn;
    @FXML private TableColumn<Utilizator, String> prenumeColumn;
    @FXML private TableColumn<Utilizator, String> numeColumn;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button previousButton;
    @FXML private Button nextButton;
    @FXML private Label pageLabel;
    @FXML private Button cereriButton;

    private Service service;
    private int pageSize;
    private int pageNumber =0;
    private int totalPages =1;

    /**
     * Called by JavaFX after the FXML is loaded: links the columns to the fields of Utilizator.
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
     * Opens the form for adding a user.
     */
    @FXML
    private void onAdd() {
        openForm(null, "Adauga utilizator");
    }

    /**
     * Opens the form in a new window that blocks the main window until it is closed.
     * The table is reloaded by the observer, not here.
     *
     * @param utilizator the user to modify, or null to add a new one
     * @param titlu the title of the window
     */
    private void openForm(Utilizator utilizator, String titlu) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/utilizator-form-view.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            UtilizatorFormController controller = loader.getController();
            controller.setService(service, utilizator);
            dialog.initOwner(utilizatorTable.getScene().getWindow());
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.setTitle(titlu);
            dialog.showAndWait();
        } catch (IOException e) {
            MessageAlert.showErrorMessage(utilizatorTable.getScene().getWindow(),"Nu pot deschide formularul: " + e.getMessage());
        }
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

        if(MessageAlert.confirm(utilizatorTable.getScene().getWindow(),"Stergi utilizatorul " + selectat.getPrenume() + " " + selectat.getNume() + "?")) {
            try {
                service.stergeUtilizator(selectat.getId());
            } catch (ServiceException | RepositoryException e) {
                MessageAlert.showErrorMessage(utilizatorTable.getScene().getWindow(),e.getMessage());
            }
        }
    }

    /**
     * Goes to the previous page.
     */
    @FXML
    private void onPrevious() {
        if(pageNumber>0)
        {
            pageNumber--;
        }
        loadPage();
    }

    /**
     * Goes to the next page.
     */
    @FXML
    private void onNext() {
        if(pageNumber<totalPages-1)
        {
            pageNumber++;
        }
        loadPage();
    }

    /**
     * Gives the service to the controller.
     *
     * @param service the service of the application
     * @param pageSize the number of users shown on a page
     */
    public void setService(Service service, int pageSize) {
        this.service = service;
        this.pageSize = pageSize;
        loadPage();
        service.addObserver(this);
    }
    @Override
    public void update() {
        loadPage();
    }
    /**
     * Reads the current page from the service and shows it in the table.
     * If the current page no longer exists (e.g. after a delete), the last page is shown.
     */
    private void loadPage() {
        Page<Utilizator> page = service.utilizatoriPePagina(pageNumber, pageSize);
        totalPages = Math.max(1, (page.getTotalNumberOfElements() + pageSize - 1) / pageSize);
        if (pageNumber >= totalPages) {
            pageNumber = totalPages - 1;
            page = service.utilizatoriPePagina(pageNumber, pageSize);
        }
        List<Utilizator> elemente = new ArrayList<>();
        page.getElementsOnPage().forEach(elemente::add);
        utilizatorTable.setItems(FXCollections.observableArrayList(elemente));
        utilizatorTable.refresh();   // equals() compares only the id, so changed names would not be redrawn
        pageLabel.setText("Pagina " + (pageNumber + 1) + " din " + totalPages);
        previousButton.setDisable(pageNumber == 0);
        nextButton.setDisable(pageNumber >= totalPages - 1);
    }
    /**
     * Opens the window with the friends and the friend requests of the selected user.
     * The window is not modal, so several of them can stay open at the same time.
     */
    @FXML
    private void onCereri() {
        Utilizator selectat = utilizatorTable.getSelectionModel().getSelectedItem();
        if (selectat == null) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cereri-view.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            CereriController controller = loader.getController();
            controller.setService(service, selectat, pageSize);
            dialog.setOnHidden(e -> controller.close());
            dialog.initOwner(utilizatorTable.getScene().getWindow());
            dialog.setTitle("Prieteni si cereri");
            dialog.show();
        } catch (IOException e) {
            MessageAlert.showErrorMessage(utilizatorTable.getScene().getWindow(),"Nu pot deschide fereastra: " + e.getMessage());
        }
    }

}
