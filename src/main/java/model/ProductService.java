package model;

import model.Product;
import model.ProductRepository;
import java.sql.SQLException;
import java.util.List;

public class ProductService {
    private final ProductRepository productRepo;

    public ProductService(ProductRepository productRepo) {
        this.productRepo = productRepo;
    }

    public List<Product> getMenuForRestaurant(int restaurantId) throws SQLException {
        return productRepo.findByRestaurant(restaurantId);
    }

    public void addProduct(String name, double price, int restaurantId) throws Exception {
        // Business Logic Example: Prevent negative prices or empty names
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }

        productRepo.insert(name, price, restaurantId);
    }

    public void removeProduct(int productId) throws SQLException {
        productRepo.delete(productId);
    }

    public void updateProduct(int id, String name, double price) throws Exception {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }
        productRepo.update(id, name, price);
    }
}