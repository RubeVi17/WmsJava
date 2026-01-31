package ui;

import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame {
    private JPanel contentPanel;
    private JLabel statusLabel;
    
    private ProductPanel productPanel;
    private StockPanel stockPanel;
    private ReportPanel reportPanel;
    
    public MainWindow() {
        setTitle("Sistema de Gestión de Almacén - WMS");
        setSize(1500, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centrar en pantalla
        
        initComponents();
        setVisible(true);
    }
    
    private void initComponents() {
        // Panel principal con BorderLayout
        setLayout(new BorderLayout(10, 10));
        
        // Barra superior con botones
        add(createTopPanel(), BorderLayout.NORTH);
        
        // Panel de contenido (cambia según la opción)
        contentPanel = new JPanel(new CardLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Inicializar paneles
        productPanel = new ProductPanel();
        stockPanel = new StockPanel();
        reportPanel = new ReportPanel();
        
        // Agregar paneles al CardLayout
        contentPanel.add(createWelcomePanel(), "WELCOME");
        contentPanel.add(productPanel, "PRODUCTS");
        contentPanel.add(stockPanel, "STOCK");
        contentPanel.add(reportPanel, "REPORTS");
        
        add(contentPanel, BorderLayout.CENTER);
        
        // Barra de estado inferior
        add(createStatusBar(), BorderLayout.SOUTH);
    }
    
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBackground(new Color(102, 126, 234));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Botones de navegación
        JButton btnHome = createNavButton("Inicio", "WELCOME");
        JButton btnProducts = createNavButton("Productos", "PRODUCTS");
        JButton btnStock = createNavButton("E/S", "STOCK");
        JButton btnReports = createNavButton("Reportes", "REPORTS");
        
        panel.add(btnHome);
        panel.add(btnProducts);
        panel.add(btnStock);
        panel.add(btnReports);
        
        return panel;
    }
    
    private JButton createNavButton(String text, String panelName) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(118, 75, 162));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 40));
        
        button.addActionListener(e -> showPanel(panelName));
        
        // Efecto hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(219, 111, 48));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(118, 75, 162));
            }
        });
        
        return button;
    }
    
    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 0, 10, 0);
        
        JLabel titleLabel = new JLabel("Sistema de Gestión de Almacén");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(new Color(102, 126, 234));
        
        JLabel subtitleLabel = new JLabel("Bienvenido al WMS v1.0");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        subtitleLabel.setForeground(Color.GRAY);

        JLabel contentLabel = new JLabel("<html><div style='text-align: center;'>Gestione eficientemente su inventario, productos y reportes desde una interfaz intuitiva y fácil de usar.</div><div style='text-align: center;'>Utilice el menú superior para navegar entre las diferentes secciones del sistema.</div></html>");
        contentLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        //Footer
        JLabel footerLabel = new JLabel("© 2026 LogiFlux Powered by CRS Software MX. Todos los derechos reservados. | a1.0.1");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        panel.add(titleLabel, gbc);
        panel.add(subtitleLabel, gbc);
        panel.add(contentLabel, gbc);
        panel.add(footerLabel, gbc);
        return panel;
    }
    
    private JPanel createStatusBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(new Color(240, 240, 240));
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        
        statusLabel = new JLabel("✓ Sistema listo");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        panel.add(statusLabel);
        
        return panel;
    }
    
    private void showPanel(String panelName) {
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        cl.show(contentPanel, panelName);
        
        // Actualizar status
        switch (panelName) {
            case "WELCOME":
                setStatus("Inicio");
                break;
            case "PRODUCTS":
                setStatus("Gestión de Productos");
                productPanel.refreshTable();
                break;
            case "STOCK":
                setStatus("Control de Stock");
                stockPanel.refreshTable();
                break;
            case "REPORTS":
                setStatus("Reportes");
                break;
        }
    }
    
    public void setStatus(String message) {
        statusLabel.setText(message);
    }
}