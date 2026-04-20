package model;

import events.EventListener;
import events.EventPublisher;
import model.Product;
import model.ProductRepository;
import utilities.Session;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductService implements EventPublisher {
    private final ProductRepository productRepo;
    private final List<EventListener> listeners = new ArrayList<>();

    public ProductService(ProductRepository productRepo) {
        this.productRepo = productRepo;
    }

    //Observer Methods
    @Override public void subscribe(EventListener listener) { listeners.add(listener); }
    @Override public void unsubscribe(EventListener listener) { listeners.remove(listener); }
    @Override public void notifyListeners(String eventType, Product product) {
        for (EventListener listener : listeners) {
            listener.update(eventType, product, Session.currentUser);
        }
    }

    public List<Product> getMenuForRestaurant(int restaurantId) throws SQLException {
        return productRepo.findByRestaurant(restaurantId);
    }

    public void addProduct(String name, double price, int restaurantId) throws Exception {
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative.");
        productRepo.insert(name, price, restaurantId);

        // Emit Event (Create a dummy product object just for the notification data)
        notifyListeners("Created", new Product(0, name, price, restaurantId));
    }

    public void updateProduct(int id, String name, double price) throws Exception {
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative.");
        productRepo.update(id, name, price);
        notifyListeners("Updated", new Product(id, name, price, 0));
    }

    public void removeProduct(int productId) throws SQLException {
        productRepo.delete(productId);
        notifyListeners("Deleted", new Product(productId, "Item ID " + productId, 0, 0));
    }
}