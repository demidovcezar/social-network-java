package app;

import Service.Service;
import controller.UtilizatorController;
import domain.CererePrietenie;
import domain.Pereche;
import domain.Prietenie;
import domain.Utilizator;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import repository.Repository;
import repository.RepositoryException;
import repository.RepositoryFactory;
import validators.CererePrietenieValidator;
import validators.PrietenieValidator;
import validators.UtilizatorValidator;
import validators.ValidationException;
import validators.Validator;

import java.io.IOException;

/**
 * JavaFX application: builds the repositories and the service, then shows the main window.
 */
public class StartApplication extends Application {
    /**
     * Builds the service, gives it to the controller and shows the main window.
     * If the configuration or the database is not available, an error message is shown instead.
     *
     * @param stage the main window
     * @throws IOException if the FXML file cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        try {
            RepositoryFactory factory = new RepositoryFactory();
            Validator<Utilizator> validatorUtilizatori = new UtilizatorValidator();
            Validator<Utilizator> maxZeceCaractere = u -> {
                if (u.getNume().length() > 10) {
                    throw new ValidationException("Numele Utilizatorul are mai mult de 10 litere");
                }
            };
            validatorUtilizatori = validatorUtilizatori.andThen(maxZeceCaractere);
            Validator<Prietenie> validatorPrietenii = new PrietenieValidator();
            Repository<Integer, Utilizator> repoUtilizatori = factory.createUtilizatorRepository(validatorUtilizatori);
            Repository<Pereche<Integer, Integer>, Prietenie> repoPrietenii = factory.createPrietenieRepository(validatorPrietenii);
            Repository<Long, CererePrietenie> repoCereri = factory.createCerereRepository(new CererePrietenieValidator());
            Service service = new Service(repoUtilizatori, repoPrietenii, repoCereri);

            FXMLLoader loader = new FXMLLoader(StartApplication.class.getResource("/utilizatori-view.fxml"));
            stage.setScene(new Scene(loader.load()));
            UtilizatorController controller = loader.getController();
            controller.setService(service, factory.getPageSize());
            stage.setTitle("Social Network");
            stage.show();
        } catch (RepositoryException e) {
            new Alert(Alert.AlertType.ERROR, "Aplicatia nu a putut porni: " + e.getMessage()).showAndWait();
        }
    }
}
