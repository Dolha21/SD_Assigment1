package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.UserService;
import model.User;
import model.UserRepository;
import utilities.DatabaseConnection;
import utilities.Session;

public class MainController {
    @FXML private ListView<User> restaurantList;
    @FXML private Button loginButton, deleteResButton;
    @FXML private Label statusLabel;

    // Updated to use Service
    private UserService userService;

    public void initialize() {
        try {
            userService = new UserService(new UserRepository(DatabaseConnection.getInstance().getConnection()));
            refreshList();
            updateUIForRole();

            restaurantList.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && restaurantList.getSelectionModel().getSelectedItem() != null) {
                    openMenu(restaurantList.getSelectionModel().getSelectedItem());
                }
            });
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void refreshList() throws Exception {
        restaurantList.getItems().setAll(userService.getRestaurants());
    }

    public void updateUIForRole() {
        if (Session.currentUser != null) {
            statusLabel.setText("Logged in as: " + Session.currentUser.getUsername() + " (" + Session.currentUser.getRole() + ")");
            loginButton.setText("Log Out");
            deleteResButton.setVisible("ADMIN".equals(Session.currentUser.getRole()));
        } else {
            statusLabel.setText("Browsing as Visitor");
            loginButton.setText("Log In");
            deleteResButton.setVisible(false);
        }
    }

    @FXML private void handleAuth() throws Exception {
        if (Session.currentUser != null) {
            Session.currentUser = null;
            updateUIForRole();
        } else {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));

            LoginController loginCtrl = loader.getController();
            loginCtrl.setMainController(this);
            stage.show();
        }
    }

    @FXML private void handleDeleteUser() throws Exception {
        User selected = restaurantList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            userService.removeUser(selected.getId());
            refreshList();
        }
    }

    private void openMenu(User restaurant) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/menu.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(restaurant.getUsername() + " - Menu");

            MenuController menuCtrl = loader.getController();
            menuCtrl.setRestaurant(restaurant);
            stage.show();
        } catch (Exception e) { e.printStackTrace(); }
    }
}