package controller;

import Service.Service;
import Service.ServiceException;
import domain.CererePrietenie;
import domain.StatusCerere;
import domain.Utilizator;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import observer.Observer;
import repository.RepositoryException;
import util.paging.Page;
import validators.ValidationException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller of the window with the friends and the friend requests of the current user.
 * It observes the service and reloads the friends and the requests after every change.
 */
public class CereriController implements Observer {
    @FXML private Label titluLabel;
    @FXML private TableView<Utilizator> prieteniTable;
    @FXML private TableColumn<Utilizator, String> prietenPrenumeColumn;
    @FXML private TableColumn<Utilizator, String> prietenNumeColumn;
    @FXML private Button previousButton;
    @FXML private Label pageLabel;
    @FXML private Button nextButton;
    @FXML private TableView<CererePrietenie> cereriTable;
    @FXML private TableColumn<CererePrietenie, Integer> deLaColumn;
    @FXML private TableColumn<CererePrietenie, LocalDateTime> dataColumn;
    @FXML private TableColumn<CererePrietenie, StatusCerere> statusColumn;
    @FXML private Button acceptButton;
    @FXML private Button rejectButton;
    @FXML private ComboBox<Utilizator> utilizatoriBox;
    @FXML private Button trimiteButton;
    private Service service;
    private Utilizator curent;
    private int pageSize;
    private int pageNumber = 0;
    private int totalPages = 1;

    /**
     * Called by JavaFX after the FXML is loaded: links the columns of the two tables to the data
     * and enables Accept and Reject only for a selected PENDING request.
     */
    @FXML
    private void initialize() {
        prietenPrenumeColumn.setCellValueFactory(new PropertyValueFactory<>("prenume"));
        prietenNumeColumn.setCellValueFactory(new PropertyValueFactory<>("nume"));
        deLaColumn.setCellValueFactory(new PropertyValueFactory<>("from"));
        dataColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        var nuPoateRaspunde = Bindings.createBooleanBinding(() -> {
            CererePrietenie selectata = cereriTable.getSelectionModel().getSelectedItem();
            return selectata == null || selectata.getStatus() != StatusCerere.PENDING;
        }, cereriTable.getSelectionModel().selectedItemProperty());
        acceptButton.disableProperty().bind(nuPoateRaspunde);
        rejectButton.disableProperty().bind(nuPoateRaspunde);
        trimiteButton.disableProperty().bind(utilizatoriBox.valueProperty().isNull());
    }

    /**
     * Reads the current page of friends of the current user and shows it.
     * If the current page no longer exists (e.g. after a friendship was removed), the last page is shown.
     */
    private void loadPrieteni() {
        Page<Utilizator> page = service.prieteniPePagina(curent.getId(), pageNumber, pageSize);
        totalPages = Math.max(1, (page.getTotalNumberOfElements() + pageSize - 1) / pageSize);
        if (pageNumber >= totalPages) {
            pageNumber = totalPages - 1;
            page = service.prieteniPePagina(curent.getId(), pageNumber, pageSize);
        }
        List<Utilizator> prieteni = new ArrayList<>();
        page.getElementsOnPage().forEach(prieteni::add);
        prieteniTable.setItems(FXCollections.observableArrayList(prieteni));
        prieteniTable.refresh();
        pageLabel.setText("Pagina " + (pageNumber + 1) + " din " + totalPages);
        previousButton.setDisable(pageNumber == 0);
        nextButton.setDisable(pageNumber >= totalPages - 1);
    }

    /**
     * Goes to the previous page of friends.
     */
    @FXML
    private void onPrevious() {
        if (pageNumber > 0) {
            pageNumber--;
            loadPrieteni();
        }
    }

    /**
     * Goes to the next page of friends.
     */
    @FXML
    private void onNext() {
        if (pageNumber < totalPages - 1) {
            pageNumber++;
            loadPrieteni();
        }
    }

    /**
     * Accepts the selected request.
     */
    @FXML
    private void onAccept() {
        raspunde(StatusCerere.APPROVED);
    }

    /**
     * Rejects the selected request.
     */
    @FXML
    private void onReject() {
        raspunde(StatusCerere.REJECTED);
    }

    /**
     * Sends a friend request to the user chosen in the list.
     */
    @FXML
    private void onTrimite() {
        Utilizator destinatar = utilizatoriBox.getValue();
        if (destinatar == null) {
            return;
        }
        try {
            service.trimiteCerere(curent.getId(), destinatar.getId());
            MessageAlert.showMessage(titluLabel.getScene().getWindow(), "Cerere trimisa",
                    "Cererea catre " + destinatar + " a fost trimisa.");
        } catch (ValidationException | ServiceException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(titluLabel.getScene().getWindow(), e.getMessage());
        }
    }
    /**
     * Gives the service and the current user to the controller, subscribes to the service
     * and loads the friends and the requests.
     *
     * @param service the service of the application
     * @param curent the user whose friends and requests are shown
     * @param pageSize the number of friends shown on a page
     */
    public void setService(Service service, Utilizator curent, int pageSize) {
        this.service = service;
        this.curent = curent;
        this.pageSize = pageSize;
        titluLabel.setText("Prieteni si cereri: " + curent.getPrenume() + " " + curent.getNume());
        service.addObserver(this);
        loadUtilizatori();
        loadPrieteni();
        loadCereri();
    }

    /**
     * Unsubscribes the controller from the service; called when its window is closed.
     */
    public void close() {
        service.removeObserver(this);
    }

    /**
     * Reloads the friends and the requests after the data has changed.
     * If the current user no longer exists, a message is shown and the window is closed.
     */
    @Override
    public void update() {
        try {
            loadUtilizatori();
            loadPrieteni();
            loadCereri();
        } catch (ServiceException e) {
            MessageAlert.showErrorMessage(titluLabel.getScene().getWindow(), e.getMessage());
            ((Stage) titluLabel.getScene().getWindow()).close();
        }
    }

    /**
     * Fills the list of possible receivers with all the users except the current one.
     */
    private void loadUtilizatori() {
        List<Utilizator> altii = new ArrayList<>();
        for (Utilizator u : service.getUtilizatori()) {
            if (!u.getId().equals(curent.getId())) {
                altii.add(u);
            }
        }
        utilizatoriBox.setItems(FXCollections.observableArrayList(altii));
    }

    /**
     * Reads the requests received by the current user and shows them.
     */
    private void loadCereri() {
        cereriTable.setItems(FXCollections.observableArrayList(service.cereriPrimite(curent.getId())));
        cereriTable.refresh();
    }

    /**
     * Answers the selected request with the given status.
     * Errors (e.g. the request was already answered) are shown in a message box.
     *
     * @param raspuns APPROVED or REJECTED
     */
    private void raspunde(StatusCerere raspuns) {
        CererePrietenie selectata = cereriTable.getSelectionModel().getSelectedItem();
        if (selectata == null) {
            return;
        }
        try {
            service.raspundeCerere(selectata.getId(), curent.getId(), raspuns);
        } catch (ValidationException | ServiceException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(titluLabel.getScene().getWindow(), e.getMessage());
        }
    }
}
