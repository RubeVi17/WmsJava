package ui;

import models.Product;
import services.ProductService;
import dto.ProductView;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;


public class ProductPanel extends JPanel {
    private ProductService productService;
    private JTable table;
    private DefaultTableModel tableModel;
    
    public ProductPanel() {
        this.productService = new ProductService();
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        
        initComponents();
        loadProducts();
    }
    
    private void initComponents() {
        // Panel superior con botones
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBackground(Color.WHITE);
        
        JButton btnAdd = createButton(" Agregar", new Color(40, 167, 69));
        JButton btnRefresh = createButton("Actualizar", new Color(23, 162, 184));
        
        btnAdd.addActionListener(e -> showAddDialog());
        btnRefresh.addActionListener(e -> refreshTable());
        
        topPanel.add(btnAdd);
        topPanel.add(btnRefresh);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Tabla de productos
        String[] columns = {"SKU", "Nombre", "Precio", "Unidad", "Stock", "Estado"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // No editable directamente
            }
        };
        
        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(102, 126, 234));
        table.getTableHeader().setForeground(Color.BLACK);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setResizingAllowed(true);
        table.getTableHeader().setReorderingAllowed(true);
        table.setAutoCreateRowSorter(true);

        // Dibujar lineas de cuadrícula
        table.setShowHorizontalLines(getFocusTraversalKeysEnabled());

        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer();
        leftRenderer.setHorizontalAlignment(SwingConstants.LEFT);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem editItem = new JMenuItem("Editar");
        JMenuItem deleteItem = new JMenuItem("Eliminar");

        deleteItem.setForeground(Color.RED);

        editItem.addActionListener(e -> showEditDialog());
        deleteItem.addActionListener(e -> deleteProduct());
        popupMenu.add(editItem);
        popupMenu.addSeparator();
        popupMenu.add(deleteItem);
        table.setComponentPopupMenu(popupMenu);

        table.getColumnModel().getColumn(0).setCellRenderer(leftRenderer); // SKU
        table.getColumnModel().getColumn(1).setCellRenderer(leftRenderer); // Nombre
        table.getColumnModel().getColumn(2).setCellRenderer(rightRenderer); // Precio
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer); // Unidad
        table.getColumnModel().getColumn(4).setCellRenderer(rightRenderer); // Stock
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer); // Estado

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                if (evt.isPopupTrigger() || SwingUtilities.isRightMouseButton(evt)) {
            
                    // Obtener la fila donde se hizo clic
                    int row = table.rowAtPoint(evt.getPoint());
                    if (row >= 0 && row < table.getRowCount()) {
                        // Seleccionar la fila automáticamente
                        table.setRowSelectionInterval(row, row);
                    }

                    // Mostrar el menú en las coordenadas del ratón
                    popupMenu.show(evt.getComponent(), evt.getX(), evt.getY());
                }
            }
        });

        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JButton createButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(130, 35));
        
        return button;
    }
    
    public void refreshTable() {
        loadProducts();
    }
    
    private void loadProducts() {
        try {
            List<ProductView> products = productService.findAll();
            
            // Limpiar tabla
            tableModel.setRowCount(0);
            
            // Llenar tabla
            for (ProductView p : products) {
                Object[] row = {
                    p.getSku(),
                    p.getName(),
                    p.getPriceDisplay(),
                    p.getUnityDisplay(),
                    p.getStockDisplay(),
                    p.getStatusDisplay()
                };
                tableModel.addRow(row);
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Error al cargar productos: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showAddDialog() {
        ProductDialog dialog = new ProductDialog((Frame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            Product product = dialog.getProduct();
            try {
                productService.create(product);
                refreshTable();
                JOptionPane.showMessageDialog(this,
                    "✓ Producto creado exitosamente",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                    "Error al crear producto: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showEditDialog() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Por favor selecciona un producto",
                "Aviso",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String sku = (String) tableModel.getValueAt(selectedRow, 0);
        
        try {
            Product product = productService.findByCode(sku, Product.class);
            ProductDialog dialog = new ProductDialog((Frame) SwingUtilities.getWindowAncestor(this), product);
            dialog.setVisible(true);
            
            if (dialog.isConfirmed()) {
                Product updatedProduct = dialog.getProduct();
                productService.update(updatedProduct);
                refreshTable();
                JOptionPane.showMessageDialog(this,
                    "✓ Producto actualizado exitosamente",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Error: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteProduct() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Por favor selecciona un producto",
                "Aviso",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String sku = (String) tableModel.getValueAt(selectedRow, 0);
        String productName = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Estás seguro de eliminar el producto: " + productName + "?",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Integer productId = productService.findByCode(sku, Product.class).getId();
                productService.delete(productId);
                refreshTable();
                JOptionPane.showMessageDialog(this,
                    "✓ Producto eliminado exitosamente",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                    "Error al eliminar: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}