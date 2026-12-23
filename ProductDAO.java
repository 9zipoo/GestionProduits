import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public List<Product> findAll() throws SQLException {
        List<Product> list = new ArrayList<>();
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM produits ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Product(rs.getInt("id"), rs.getString("name"),
                        rs.getBigDecimal("price"), rs.getInt("qty"), rs.getString("category")));
            }
        }
        return list;
    }

    // ajout si id == 0, sinon modification
    public void save(Product p) throws SQLException {
        String sql = p.id == 0
                ? "INSERT INTO produits (name, price, qty, category) VALUES (?, ?, ?, ?)"
                : "UPDATE produits SET name=?, price=?, qty=?, category=? WHERE id=?";
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.name);
            ps.setBigDecimal(2, p.price);
            ps.setInt(3, p.qty);
            ps.setString(4, p.category);
            if (p.id != 0) ps.setInt(5, p.id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM produits WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
