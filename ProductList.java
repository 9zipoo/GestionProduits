import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductList extends JFrame {
    private final ProductDAO dao = new ProductDAO();
    private List<Product> products = new ArrayList<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Name", "Price", "Qty", "Category", "Actions"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return column == 4; // seulement les boutons
        }
    };
    private final JTable table = new JTable(model);

    public ProductList() {
        super("Gestion des produits");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel title = new JLabel("Liste produits");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        JButton btnAdd = new JButton("Ajout nouveau");
        btnAdd.addActionListener(e -> openForm(null));

        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.WEST);
        top.add(btnAdd, BorderLayout.EAST);

        table.setRowHeight(36);
        TableColumn actions = table.getColumnModel().getColumn(4);
        actions.setPreferredWidth(180);
        actions.setCellRenderer(new ActionsCell());
        actions.setCellEditor(new ActionsCell());

        JPanel root = new JPanel(new BorderLayout(0, 15));
        root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        root.add(top, BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);
        setContentPane(root);
        setSize(750, 450);
        setLocationRelativeTo(null);
        refresh();
    }

    private void refresh() {
        try {
            products = dao.findAll();
            model.setRowCount(0);
            for (Product p : products) {
                model.addRow(new Object[]{p.name, p.price, p.qty, p.category, ""});
            }
        } catch (SQLException ex) {
            error(ex);
        }
    }

    private void openForm(Product p) {
        new ProductForm(this, p).setVisible(true); // bloque jusqu'a la fermeture
        refresh();
    }

    private void delete(Product p) {
        int answer = JOptionPane.showConfirmDialog(this, "Supprimer " + p.name + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            dao.delete(p.id);
            refresh();
        } catch (SQLException ex) {
            error(ex);
        }
    }

    private void error(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Erreur base de donnees : " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    // boutons Modify / Delete dans la colonne Actions
    private class ActionsCell extends AbstractCellEditor implements TableCellRenderer, TableCellEditor {
        private final JPanel panel = new JPanel(new GridLayout(1, 2, 5, 0));
        private int row;

        ActionsCell() {
            JButton btnModify = new JButton("Modify");
            JButton btnDelete = new JButton("Delete");
            panel.add(btnModify);
            panel.add(btnDelete);
            btnModify.addActionListener(e -> {
                Product p = products.get(row);
                fireEditingStopped();
                openForm(p);
            });
            btnDelete.addActionListener(e -> {
                Product p = products.get(row);
                fireEditingStopped();
                delete(p);
            });
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value,
                boolean selected, boolean focus, int r, int c) {
            return panel;
        }

        @Override
        public Component getTableCellEditorComponent(JTable t, Object value,
                boolean selected, int r, int c) {
            row = r;
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ProductList().setVisible(true));
    }
}
