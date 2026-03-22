package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import model.ProductService;
import model.Product;
import model.User;
import model.ProductRepository;
import utilities.DatabaseConnection;
import utilities.Session;

import java.util.Comparator;

public class MenuController {
    @FXML private ListView<Product> productList;
    @FXML private TextField nameField, priceField, searchField;
    @FXML private ComboBox<String> sortComboBox;
    @FXML private HBox adminControls;

    private ProductService productService;
    private User currentRestaurant;

    // These lists handle the searching and sorting magic
    private ObservableList<Product> masterData = FXCollections.observableArrayList();
    private FilteredList<Product> filteredData;
    private SortedList<Product> sortedData;

    public void setRestaurant(User restaurant) {
        this.currentRestaurant = restaurant;
        try {
            productService = new ProductService(new ProductRepository(DatabaseConnection.getConnection()));
            setupSearchAndSort();
            refreshMenu();

            // Show CRUD controls only to the owner
            boolean hasAccess = Session.currentUser != null && (
                    "ADMIN".equals(Session.currentUser.getRole()) ||
                            ("RESTAURANT".equals(Session.currentUser.getRole()) && Session.currentUser.getId() == restaurant.getId())
            );

            adminControls.setVisible(hasAccess);
            adminControls.setManaged(hasAccess);

            // Auto-fill text fields when clicking a product to make updating easier
            productList.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    nameField.setText(newSelection.getName());
                    priceField.setText(String.valueOf(newSelection.getPrice()));
                }
            });

        } catch (Exception e) { e.printStackTrace(); }
    }

    private void setupSearchAndSort() {
        // 1. Wrap the master list in a FilteredList
        filteredData = new FilteredList<>(masterData, p -> true);

        // 2. Set the filter logic based on the search bar
        searchField.textProperty().addListener((obs, oldValue, newValue) -> {
            filteredData.setPredicate(product -> {
                if (newValue == null || newValue.isEmpty()) return true;
                return product.getName().toLowerCase().contains(newValue.toLowerCase());
            });
        });

        // 3. Wrap the FilteredList in a SortedList
        sortedData = new SortedList<>(filteredData);

        // 4. Setup the sorting dropdown
        sortComboBox.getItems().addAll("Name (A-Z)", "Price (Low-High)", "Price (High-Low)");
        sortComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null) return;
            if (newVal.equals("Name (A-Z)")) sortedData.setComparator(Comparator.comparing(Product::getName));
            else if (newVal.equals("Price (Low-High)")) sortedData.setComparator(Comparator.comparingDouble(Product::getPrice));
            else if (newVal.equals("Price (High-Low)")) sortedData.setComparator(Comparator.comparingDouble(Product::getPrice).reversed());
        });

        // 5. Bind the ListView to the final sorted/filtered data
        productList.setItems(sortedData);
    }

    private void refreshMenu() throws Exception {
        masterData.setAll(productService.getMenuForRestaurant(currentRestaurant.getId()));
    }

    @FXML private void handleAdd() throws Exception {
        productService.addProduct(nameField.getText(), Double.parseDouble(priceField.getText()), currentRestaurant.getId());
        refreshMenu();
        clearFields();
    }

    @FXML private void handleUpdate() throws Exception {
        Product selected = productList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            productService.updateProduct(selected.getId(), nameField.getText(), Double.parseDouble(priceField.getText()));
            refreshMenu();
            clearFields();
        }
    }

    @FXML private void handleDelete() throws Exception {
        Product selected = productList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            productService.removeProduct(selected.getId());
            refreshMenu();
            clearFields();
        }
    }

    private void clearFields() {
        nameField.clear();
        priceField.clear();
    }
}