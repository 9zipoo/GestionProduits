import java.math.BigDecimal;

public class Product {
    final int id; // 0 = nouveau produit
    final String name;
    final BigDecimal price;
    final int qty;
    final String category;

    public Product(int id, String name, BigDecimal price, int qty, String category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.qty = qty;
        this.category = category;
    }
}
