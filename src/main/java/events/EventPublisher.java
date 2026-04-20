package events;

import model.Product;

public interface EventPublisher {
    void subscribe(EventListener listener);
    void unsubscribe(EventListener listener);
    void notifyListeners(String eventType, Product product);
}