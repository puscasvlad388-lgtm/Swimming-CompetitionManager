import controller.LoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import network.client.ConcursServicesRpcProxy;
import service.IConcursServices;

import java.io.IOException;

public class MainFX extends Application {
    private IConcursServices server;

    @Override
    public void start(Stage primaryStage) throws Exception {

        System.out.println("Initializare proxy catre server: 127.0.0.1:55555");
        server = new ConcursServicesRpcProxy("127.0.0.1", 55555);

        initView(primaryStage);
        primaryStage.setTitle("Concurs Inot - Autentificare");
        primaryStage.show();
    }

    private void initView(Stage primaryStage) throws IOException {
        java.net.URL fxmlLocation = getClass().getResource("/views/login-view.fxml");
        if (fxmlLocation == null) {
            throw new IOException("Eroare: Fișierul /views/login-view.fxml nu a fost găsit în resources!");
        }

        FXMLLoader loader = new FXMLLoader(fxmlLocation);
        Scene scene = new Scene(loader.load());

        LoginController controller = loader.getController();
        controller.setService(server);

        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}