package events;
import model.Product;
import model.User;

public interface EventListener {
    void update(String eventType, Product product, User user);
}