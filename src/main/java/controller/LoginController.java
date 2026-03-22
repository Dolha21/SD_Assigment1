package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.UserService;
import model.User;
import model.UserRepository;
import utilities.DatabaseConnection;
import utilities.Session;

public class LoginController {
    @FXML private TextField userField;
    @FXML private PasswordField passField;
    private MainController mainController;

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    @FXML private void handleLogin() {
        try {
            // Updated to use the new Service layer
            UserService userService = new UserService(new UserRepository(DatabaseConnection.getConnection()));
            User user = userService.authenticate(userField.getText(), passField.getText());

            if (user != null) {
                Session.currentUser = user;
                mainController.updateUIForRole();
                ((Stage) userField.getScene().getWindow()).close();
            } else {
                Alert a = new Alert(Alert.AlertType.ERROR, "Invalid credentials!");
                a.show();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML private void handleGuest() {
        Session.currentUser = null;
        mainController.updateUIForRole();
        ((Stage) userField.getScene().getWindow()).close();
    }
}