package controller;

import Service.Service;
import Service.ServiceException;
import domain.CererePrietenie;
import domain.StatusCerere;
import domain.Utilizator;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.stage.Window;
import observer.Observer;
import repository.RepositoryException;
import util.paging.Page;
import validators.ValidationException;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller of the window with the friends and the friend requests of the current user.
 * It shows the friends page by page and the received requests, and lets the user
 * send a request, accept it or reject it. It observes the service and reloads after every change.
 */
public class CereriController implements Observer {
    private static final DateTimeFormatter FORMAT_DATA = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @FXML private Label titluLabel;
    @FXML private TableView<Utilizator> prieteniTable;
    @FXML private TableColumn<Utilizator, String> prietenPrenumeColumn;
    @FXML private TableColumn<Utilizator, String> prietenNumeColumn;
    @FXML private Button previousButton;
    @FXML private Label pageLabel;
    @FXML private Button nextButton;
    @FXML private TableView<CererePrietenie> cereriTable;
    @FXML private TableColumn<CererePrietenie, String> deLaColumn;
    @FXML private TableColumn<CererePrietenie, String> dataColumn;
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
    private final Map<Integer, Utilizator> utilizatori = new HashMap<>();

    /**
     * Called by JavaFX after the FXML is loaded: links the columns to the data
     * and enables the buttons only when their action is possible.
     */
    @FXML
    private void initialize() {
        prietenPrenumeColumn.setCellValueFactory(new PropertyValueFactory<>("prenume"));
        prietenNumeColumn.setCellValueFactory(new PropertyValueFactory<>("nume"));
        deLaColumn.setCellValueFactory(cell -> {
            Utilizator expeditor = utilizatori.get(cell.getValue().getFrom());
            String text = expeditor == null ? String.valueOf(cell.getValue().getFrom()) : expeditor.toString();
            return new SimpleStringProperty(text);
        });
        dataColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDate().format(FORMAT_DATA)));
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
     * Gives the service and the current user to the controller, subscribes to the service
     * and loads the data.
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
        reloadAll();
    }

    /**
     * Unsubscribes the controller from the service; called when its window is closed.
     */
    public void close() {
        service.removeObserver(this);
    }

    /**
     * Reloads the data after a change. If the current user no longer exists, the window is closed.
     */
    @Override
    public void update() {
        try {
            reloadAll();
        } catch (ServiceException e) {
            Window fereastra = titluLabel.getScene().getWindow();
            MessageAlert.showErrorMessage(fereastra, "Utilizator indisponibil", e.getMessage());
            ((Stage) fereastra).close();
        }
    }

    /**
     * Reloads the users, the current page of friends and the received requests.
     */
    private void reloadAll() {
        loadUtilizatori();
        loadPrieteni();
        loadCereri();
    }

    /**
     * Reads all the users: they fill the list of possible receivers and give names to the senders.
     */
    private void loadUtilizatori() {
        utilizatori.clear();
        List<Utilizator> altii = new ArrayList<>();
        for (Utilizator u : service.getUtilizatori()) {
            utilizatori.put(u.getId(), u);
            if (!u.getId().equals(curent.getId())) {
                altii.add(u);
            }
        }
        utilizatoriBox.setItems(FXCollections.observableArrayList(altii));
    }

    /**
     * Reads the current page of friends of the current user and shows it.
     * If the current page no longer exists, the last page is shown.
     */
    private void loadPrieteni() {
        Page<Utilizator> pagina = service.prieteniPePagina(curent.getId(), pageNumber, pageSize);
        totalPages = Math.max(1, (pagina.getTotalNumberOfElements() + pageSize - 1) / pageSize);
        if (pageNumber >= totalPages) {
            pageNumber = totalPages - 1;
            pagina = service.prieteniPePagina(curent.getId(), pageNumber, pageSize);
        }
        List<Utilizator> prieteni = new ArrayList<>();
        pagina.getElementsOnPage().forEach(prieteni::add);
        prieteniTable.setItems(FXCollections.observableArrayList(prieteni));
        pageLabel.setText("Pagina " + (pageNumber + 1) + " din " + totalPages);
        previousButton.setDisable(pageNumber == 0);
        nextButton.setDisable(pageNumber >= totalPages - 1);
    }

    /**
     * Reads the requests received by the current user and shows them.
     */
    private void loadCereri() {
        cereriTable.setItems(FXCollections.observableArrayList(service.cereriPrimite(curent.getId())));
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
     * Accepts the selected request; the friendship is saved.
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
     * Answers the selected request with the given status.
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
            MessageAlert.showErrorMessage(titluLabel.getScene().getWindow(), "Raspuns esuat", e.getMessage());
        }
    }

    /**
     * Sends a friend request from the current user to the user chosen in the list.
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
            MessageAlert.showErrorMessage(titluLabel.getScene().getWindow(), "Trimitere esuata", e.getMessage());
        }
    }
}
