package cl.duoc.tecnofix;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 980, 600);
        scene.getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());
        stage.setTitle("TecnoFix — Gestión de Servicio Técnico");
        stage.setScene(scene);
        stage.show();
    }
}
