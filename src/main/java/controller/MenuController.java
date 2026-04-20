package controller;

import export.CsvExportStrategy;
import export.ExportStrategy;
import export.JsonExportStrategy;
import export.XmlExportStrategy;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import model.*;
import utilities.DatabaseConnection;
import utilities.Session;

import java.io.File;
import java.util.Comparator;

public class MenuController {
    @FXML private ListView<Product> productList;
    @FXML private TextField nameField, priceField, searchField;
    @FXML private ComboBox<String> sortComboBox;
    @FXML private HBox adminControls;
    @FXML private ComboBox<String> exportFormatBox;

    private ProductService productService;
    private User currentRestaurant;

    private ObservableList<Product> masterData = FXCollections.observableArrayList();
    private FilteredList<Product> filteredData;
    private SortedList<Product> sortedData;

    public void setRestaurant(User restaurant) {
        this.currentRestaurant = restaurant;
        try {
            productService = new ProductService(new ProductRepository(DatabaseConnection.getInstance().getConnection()));
            productService.subscribe(new NotificationService());
            setupSearchAndSort();
            refreshMenu();

            exportFormatBox.getItems().addAll("CSV", "XML", "JSON");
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
        filteredData = new FilteredList<>(masterData, p -> true);

        searchField.textProperty().addListener((obs, oldValue, newValue) -> {
            filteredData.setPredicate(product -> {
                if (newValue == null || newValue.isEmpty()) return true;
                return product.getName().toLowerCase().contains(newValue.toLowerCase());
            });
        });

        sortedData = new SortedList<>(filteredData);

        sortComboBox.getItems().addAll("Name (A-Z)", "Price (Low-High)", "Price (High-Low)");
        sortComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null) return;
            if (newVal.equals("Name (A-Z)")) sortedData.setComparator(Comparator.comparing(Product::getName));
            else if (newVal.equals("Price (Low-High)")) sortedData.setComparator(Comparator.comparingDouble(Product::getPrice));
            else if (newVal.equals("Price (High-Low)")) sortedData.setComparator(Comparator.comparingDouble(Product::getPrice).reversed());
        });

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

    @FXML
    private void handleExport() {
        String format = exportFormatBox.getValue();
        if (format == null) return;

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Export File");
        fileChooser.setInitialFileName("menu_export." + format.toLowerCase());
        File file = fileChooser.showSaveDialog(productList.getScene().getWindow());

        if (file != null) {
            try {
                ExportStrategy strategy;
                if (format.equals("CSV")) strategy = new CsvExportStrategy();
                else if (format.equals("XML")) strategy = new XmlExportStrategy();
                else strategy = new JsonExportStrategy();

                // Notice we export `sortedData` so it respects the user's active filters/sorting!
                strategy.export(sortedData, file);

                System.out.println("Exported successfully to " + file.getAbsolutePath());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    private void clearFields() {
        nameField.clear();
        priceField.clear();
    }
}