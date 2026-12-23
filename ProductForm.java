import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;

public class ProductForm extends JDialog {
    private final JTextField txtName = new JTextField(18);
    private final JTextField txtPrice = new JTextField(18);
    private final JTextField txtQty = new JTextField(18);
    private final JTextField txtCategory = new JTextField(18);
    private final int id;

    public ProductForm(JFrame parent, Product p) {
        super(parent, p == null ? "Ajout Produit" : "Modifier Produit", true);
        id = p == null ? 0 : p.id;
        if (p != null) {
            txtName.setText(p.name);
            txtPrice.setText(p.price.toString());
            txtQty.setText(String.valueOf(p.qty));
            txtCategory.setText(p.category);
        }

        JPanel fields = new JPanel(new GridLayout(4, 2, 10, 15));
        fields.add(new JLabel("Name"));     fields.add(txtName);
        fields.add(new JLabel("Price"));    fields.add(txtPrice);
        fields.add(new JLabel("Qty"));      fields.add(txtQty);
        fields.add(new JLabel("Category")); fields.add(txtCategory);

        JButton btnSave = new JButton("Enregistrer");
        btnSave.addActionListener(e -> save());
        getRootPane().setDefaultButton(btnSave);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.add(btnSave);

        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        root.add(fields, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);
        pack();
        setLocationRelativeTo(parent);
    }

    private void save() {
        String name = txtName.getText().trim();
        String category = txtCategory.getText().trim();
        if (name.isEmpty() || category.isEmpty()) {
            error("Name et Category sont obligatoires.");
            return;
        }
        try {
            BigDecimal price = new BigDecimal(txtPrice.getText().trim().replace(',', '.'));
            int qty = Integer.parseInt(txtQty.getText().trim());
            if (price.signum() < 0 || qty < 0) {
                error("Price et Qty doivent etre positifs.");
                return;
            }
            new ProductDAO().save(new Product(id, name, price, qty, category));
            dispose();
        } catch (NumberFormatException ex) {
            error("Price ou Qty invalide.");
        } catch (SQLException ex) {
            error("Erreur base de donnees : " + ex.getMessage());
        }
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
