package cl.duoc.biblioteca;

import cl.duoc.biblioteca.controller.MainController;
import cl.duoc.biblioteca.dao.MaterialDAO;
import cl.duoc.biblioteca.dao.MaterialDAOImpl;
import cl.duoc.biblioteca.repository.MaterialRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        MaterialDAO dao = new MaterialDAOImpl();
        MaterialRepository repository = new MaterialRepository(dao);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        loader.setControllerFactory(c -> new MainController(repository));

        Scene scene = new Scene(loader.load());
        stage.setTitle("Catálogo de biblioteca");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
