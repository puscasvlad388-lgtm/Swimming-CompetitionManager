package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Angajat;
import service.IConcursServices;

import java.io.IOException;

public class LoginController {
    private IConcursServices service;

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    public void setService(IConcursServices service) {
        this.service = service;
    }

    @FXML
    public void handleLogin() {
        String user = usernameField.getText();
        String pass = passwordField.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            showAlert("Eroare", "Te rugam sa introduci username-ul si parola!");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/main-view.fxml"));
            Parent root = loader.load();
            MainController mainCtrl = loader.getController();

            Angajat angajat = service.login(user, pass, mainCtrl);

            mainCtrl.setService(service, angajat);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Concurs Inot - Oficiu: " + angajat.getUsername());
            stage.setOnCloseRequest(event -> {
                mainCtrl.handleLogout();
                System.exit(0);
            });
            stage.show();
            usernameField.getScene().getWindow().hide();

        } catch (Exception e) {
            showAlert("Eroare Login", e.getMessage());
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}