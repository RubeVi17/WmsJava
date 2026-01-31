package ui;

import dto.StockView;
import services.StockService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class StockPanel extends JPanel {
    private StockService stockService;
    private JTable table;
    private DefaultTableModel tableModel;
    
    public StockPanel() {
        this.stockService = new StockService();
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        
        initComponents();
        loadProducts();
    }
    
    private void initComponents() {
        // Panel superior con botones
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBackground(Color.WHITE);
        JButton btnRefresh = createButton("Actualizar", new Color(23, 162, 184));
        
        btnRefresh.addActionListener(e -> refreshTable());
        
        topPanel.add(btnRefresh);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Tabla de productos
        String[] columns = {"Fecha", "Bodega", "Producto", "Cantidad","Tipo de referencia", "Etapa de flujo"};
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

        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer();
        leftRenderer.setHorizontalAlignment(SwingConstants.LEFT);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        
        table.getColumnModel().getColumn(0).setCellRenderer(leftRenderer); // Fecha
        table.getColumnModel().getColumn(1).setCellRenderer(leftRenderer); // Bodega
        table.getColumnModel().getColumn(2).setCellRenderer(leftRenderer); // Producto
        table.getColumnModel().getColumn(3).setCellRenderer(rightRenderer); // Cantidad
        table.getColumnModel().getColumn(4).setCellRenderer(leftRenderer); // Tipo de referencia
        table.getColumnModel().getColumn(5).setCellRenderer(leftRenderer); // Etapa de flujo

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
            List<StockView> products = stockService.findAllWithDetails();
            
            // Limpiar tabla
            tableModel.setRowCount(0);
            
            // Llenar tabla
            for (StockView p : products) {
                Object[] row = {
                    p.getCreatedAtDisplay(),
                    p.getWarehouseName(),
                    p.getProductDisplayName(),
                    p.getQuantityDisplay(),
                    p.getReferenceType(),
                    p.getFlowStageName()
                };
                tableModel.addRow(row);
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Error al cargar el stock: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
}