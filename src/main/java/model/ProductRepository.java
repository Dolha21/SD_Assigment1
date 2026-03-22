package model;
import model.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductRepository {
    private final Connection conn;
    public ProductRepository(Connection conn) { this.conn = conn; }

    public List<Product> findByRestaurant(int restaurantId) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE restaurant_id = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, restaurantId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) list.add(new Product(rs.getInt("id"), rs.getString("name"), rs.getDouble("price"), rs.getInt("restaurant_id")));
        }
        return list;
    }

    public void insert(String name, double price, int restaurantId) throws SQLException {
        String sql = "INSERT INTO products (name, price, restaurant_id) VALUES (?, ?, ?)";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, name); pst.setDouble(2, price); pst.setInt(3, restaurantId);
            pst.executeUpdate();
        }
    }

    public void delete(int productId) throws SQLException {
        String sql = "DELETE FROM products WHERE id = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, productId); pst.executeUpdate();
        }
    }

    public void update(int id, String newName, double newPrice) throws SQLException {
        String sql = "UPDATE products SET name = ?, price = ? WHERE id = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, newName);
            pst.setDouble(2, newPrice);
            pst.setInt(3, id);
            pst.executeUpdate();
        }
    }
}