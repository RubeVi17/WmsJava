package ui;

import models.Product;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

public class ProductDialog extends JDialog {
    private JTextField txtSku;
    private JTextField txtName;
    private JTextArea txtDescription;
    private JComboBox<String> unityCombo;
    private JTextField txtCost;
    private JTextField txtPrice;
    private JComboBox<String> statusCombo;
    
    
    private boolean confirmed = false;
    private Product product;
    
    public ProductDialog(Frame parent, Product existingProduct) {
        super(parent, existingProduct == null ? "Agregar Producto" : "Editar Producto", true);
        this.product = existingProduct;
        
        setLayout(new BorderLayout(20, 20));
        
        initComponents();
        
        if (existingProduct != null) {
            fillFields(existingProduct);
        }

        setSize(900, 500);
        setLocationRelativeTo(parent);
    }

    private void initComponents() {// Panel principal con margen generoso
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        // Panel del formulario
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); // Espaciado entre componentes
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Segoe UI", Font.BOLD, 13);
        Color labelColor = new Color(70, 70, 70);

        // --- FILA 0: SKU ---
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0; // No se expande
        gbc.anchor = GridBagConstraints.EAST; // Alineado a la derecha de la etiqueta
        JLabel lblSku = new JLabel("SKU:");
        lblSku.setFont(labelFont);
        lblSku.setForeground(labelColor);
        formPanel.add(lblSku, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0; // El campo de texto se expande para llenar el ancho
        txtSku = new JTextField();
        styleTextField(txtSku);
        formPanel.add(txtSku, gbc);

        // --- Fila 0: UNIDAD ---
        gbc.gridx = 2; gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel lblUnityCode = new JLabel("Código de Unidad:");
        lblUnityCode.setFont(labelFont);
        lblUnityCode.setForeground(labelColor);
        formPanel.add(lblUnityCode, gbc);

        gbc.gridx = 3;
        gbc.weightx = 1.0;
        unityCombo = new JComboBox<>(new String[]{"KGM", "TNE", "LTR", "MTK", "C62", "C39", "C40", "C81", "H87"});
        unityCombo.setBackground(Color.WHITE);
        unityCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(unityCombo, gbc);

        // --- FILA 1: NOMBRE ---
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel lblName = new JLabel("Nombre:");
        lblName.setFont(labelFont);
        lblName.setForeground(labelColor);
        formPanel.add(lblName, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtName = new JTextField();
        styleTextField(txtName);
        formPanel.add(txtName, gbc);

        // --- FILA 2: DESCRIPCIÓN ---
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHEAST; // Alineado arriba y a la derecha
        JLabel lblDesc = new JLabel("Descripción:");
        lblDesc.setFont(labelFont);
        lblDesc.setForeground(labelColor);
        formPanel.add(lblDesc, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtDescription = new JTextArea(4, 20);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        JScrollPane scrollDesc = new JScrollPane(txtDescription);
        scrollDesc.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        formPanel.add(scrollDesc, gbc);

        // --- FILA 3: ESTADO ---
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel lblStatus = new JLabel("Estado:");
        lblStatus.setFont(labelFont);
        lblStatus.setForeground(labelColor);
        formPanel.add(lblStatus, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        statusCombo = new JComboBox<>(new String[]{"Activo", "Inactivo"});
        statusCombo.setBackground(Color.WHITE);
        statusCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(statusCombo, gbc);

        // --- FILA 4: PRECIO ---
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel lblPrice = new JLabel("Precio:");
        lblPrice.setFont(labelFont);
        lblPrice.setForeground(labelColor);
        formPanel.add(lblPrice, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtPrice = new JTextField();
        styleTextField(txtPrice);
        formPanel.add(txtPrice, gbc);

        // --- Fila 4: Costo ---
        gbc.gridx = 2; gbc.gridy = 4;
        gbc.weightx = 0;
        gbc.insets = new Insets(10, 40, 10, 10); // Espaciado extra a la izquierda
        JLabel lblCost = new JLabel("Costo:");
        lblCost.setFont(labelFont);
        lblCost.setForeground(labelColor);
        formPanel.add(lblCost, gbc);
        gbc.gridx = 3;
        gbc.weightx = 1.0;
        txtCost = new JTextField();
        styleTextField(txtCost);
        formPanel.add(txtCost, gbc);

        // Agregar el formulario al norte para que no se estire verticalmente de forma fea
        mainPanel.add(formPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);

        // --- BOTONES ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        buttonPanel.setBackground(new Color(245, 245, 245)); // Gris muy claro para diferenciar el fondo

        JButton btnSave = createStyledButton("Guardar", new Color(102, 126, 234));
        btnSave.addActionListener(e -> save());
        
        JButton btnCancel = createStyledButton("Cancelar", new Color(180, 180, 180));
        btnCancel.addActionListener(e -> dispose());

        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void fillFields(Product p) {
        txtSku.setText(p.getSku());
        txtName.setText(p.getName());
        txtDescription.setText(p.getDescription());
        unityCombo.setSelectedItem(p.getUnityCode());
        statusCombo.setSelectedIndex(p.getStatus() == 1 ? 0 : 1);
        txtCost.setText(p.getCost().toString());
        txtPrice.setText(p.getPrice().toString());
    }
    
    private void save() {
        try {
            String sku = txtSku.getText().trim();
            String name = txtName.getText().trim();
            String description = txtDescription.getText().trim();
            BigDecimal price = new BigDecimal(txtPrice.getText().trim());
            BigDecimal cost = new BigDecimal(txtCost.getText().trim());
            // Crear un arreglo con las validaciones necesarias
            
            if (sku.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Código y Nombre son obligatorios",
                    "Validación",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (product == null) {
                product = new Product();
                product.setProductId(6); // O el ID que corresponda
                product.setSku(sku);
                product.setName(name);
                product.setPrice(price);
                product.setCost(cost);
                product.setUnityCode((String) unityCombo.getSelectedItem());
                product.setUnityName("prueba");
                product.setStatus(statusCombo.getSelectedIndex() == 0 ? 1 : 0);
                //Guardar nuevo producto
            } else {
                product.setSku(sku);
                product.setName(name);
                product.setPrice(price);
                product.setCost(cost);
                product.setUnityCode((String) unityCombo.getSelectedItem());
                product.setStatus(statusCombo.getSelectedIndex() == 0 ? 1 : 0);
            }
            
            product.setDescription(description);
            
            confirmed = true;
            dispose();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Error en formato numérico",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public Product getProduct() {
        return product;
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(200, 30));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 7, 5, 7) // Padding interno
        ));
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25)); // Padding interno
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}