package cl.duoc.espaciodeportivo;

import cl.duoc.espaciodeportivo.controller.MainController;
import cl.duoc.espaciodeportivo.dao.ReservaMySQLDAO;
import cl.duoc.espaciodeportivo.repository.ReservaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/espaciodeportivo/view/main-view.fxml"));
        Scene scene = new Scene(loader.load());

        // Inyección de dependencias: el controlador solo conoce ReservaRepository (IE 3.4.1)
        MainController controller = loader.getController();
        ReservaRepository repository = new ReservaRepository(new ReservaMySQLDAO());
        controller.setRepository(repository);

        stage.setTitle("Espacio Deportivo Duoc");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
