package ui;

import dto.StockView;
import services.StockService;
import services.ProductService;
import org.jfree.chart.*;
import org.jfree.chart.plot.*;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.ui.*;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;

public class ReportPanel extends JPanel {
    
    private StockService stockService;
    private ProductService productService;

    private JPanel chartPanel;
    private JComboBox<String> chartTypeComboBox;

    public ReportPanel(){
        this.stockService = new StockService();
        this.productService = new ProductService();

        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        initComponents();
    }

    private void initComponents(){
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBackground(Color.WHITE);

        JLabel lblChart = new JLabel("Tipo de Gráfico:");
        lblChart.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        chartTypeComboBox = new JComboBox<>(new String[]{
            "Movimientos por Dia",
            "Top 5 Productos",
            "Stock actual",
            "Entradas vs Salidas",
            "Movimientos por Bodega"
        });
        chartTypeComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chartTypeComboBox.setPreferredSize(new Dimension(250, 30));

        JButton btnGenerate = new JButton("Generar");
        btnGenerate.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnGenerate.setBackground(new Color(102, 126, 234));
        btnGenerate.setForeground(Color.WHITE);
        btnGenerate.setFocusPainted(false);
        btnGenerate.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGenerate.addActionListener(e -> generateChart());

        topPanel.add(lblChart);
        topPanel.add(chartTypeComboBox);
        topPanel.add(btnGenerate);

        add(topPanel, BorderLayout.NORTH);

        chartPanel = new JPanel(new BorderLayout());
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        JLabel welcomeLabel = new JLabel("Seleccione un tipo de gráfico y presione 'Generar' para ver el reporte.");
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        welcomeLabel.setForeground(Color.GRAY);
        chartPanel.add(welcomeLabel, BorderLayout.CENTER);

        add(chartPanel, BorderLayout.CENTER);
    }

    private void generateChart(){
        String selectedChart = (String) chartTypeComboBox.getSelectedItem();
        
        chartPanel.removeAll();

        try {
            switch (selectedChart) {
                case "Movimientos por Dia":
                    showMovementsByDay();
                    break;
                case "Top 5 Productos":
                    showTopProducts();
                    break;
                case "Stock actual":
                    showCurrentStock();
                    break;
                case "Entradas vs Salidas":
                    showInVsOut();
                    break;
                case "Movimientos por Bodega":
                    showMovementsByWarehouse();
                    break;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al generar el gráfico: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        chartPanel.revalidate();
        chartPanel.repaint();
    }

    private void showMovementsByDay() throws SQLException {
        List<StockView> stocks = stockService.findAllWithDetails();
        
        // Agrupar por fecha y producto
        Map<String, Map<String, Integer>> movementsByDayAndProduct = new TreeMap<>();
        
        for (StockView s : stocks) {
            String date = s.getCreatedAt().toLocalDate().toString();
            String product = s.getProductName();
            
            // Inicializar mapa interno si no existe
            if (!movementsByDayAndProduct.containsKey(date)) {
                movementsByDayAndProduct.put(date, new HashMap<>());
            }
            
            Map<String, Integer> productMap = movementsByDayAndProduct.get(date);
            productMap.put(product, productMap.getOrDefault(product, 0) + 1);
        }
        
        // Obtener lista única de productos
        Set<String> allProducts = new HashSet<>();
        for (StockView s : stocks) {
            allProducts.add(s.getProductName());
        }
        
        // Crear dataset
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        for (Map.Entry<String, Map<String, Integer>> dateEntry : movementsByDayAndProduct.entrySet()) {
            String date = dateEntry.getKey();
            Map<String, Integer> productMovements = dateEntry.getValue();
            
            // Agregar datos para cada producto (incluso si es 0)
            for (String product : allProducts) {
                Integer count = productMovements.getOrDefault(product, 0);
                dataset.addValue(count, product, date);
            }
        }
        
        // Crear gráfica
        JFreeChart chart = ChartFactory.createLineChart(
            "Movimientos de Stock por Dia (Desglosado por Producto)",
            "Fecha",
            "Cantidad de Movimientos",
            dataset,
            PlotOrientation.VERTICAL,
            true,  // Leyenda activada
            true,  // Tooltips activados
            false
        );
        
        customizeLineChart(chart);
        
        ChartPanel panel = new ChartPanel(chart);
        panel.setMouseWheelEnabled(true); // Zoom con scroll
        chartPanel.add(panel, BorderLayout.CENTER);
    }

    private void showTopProducts() throws SQLException {
        List<StockView> stocks = stockService.findAllWithDetails();
        
        // Contar movimientos por producto
        Map<String, Integer> productMovements = new HashMap<>();
        
        for (StockView s : stocks) {
            String productKey = s.getProductName();
            productMovements.put(productKey, productMovements.getOrDefault(productKey, 0) + 1);
        }
        
        // Ordenar y tomar top 10
        List<Map.Entry<String, Integer>> topProducts = productMovements.entrySet()
            .stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(10)
            .collect(Collectors.toList());
        
        // Crear dataset
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, Integer> entry : topProducts) {
            dataset.addValue(entry.getValue(), "Movimientos", entry.getKey());
        }
        
        // Crear gráfica
        JFreeChart chart = ChartFactory.createBarChart(
            "Top 10 Productos con Mas Movimientos",
            "Producto",
            "Cantidad de Movimientos",
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        );
        
        customizeChart(chart);
        
        // Rotar etiquetas del eje X
        CategoryPlot plot = chart.getCategoryPlot();
        plot.getDomainAxis().setCategoryLabelPositions(
            org.jfree.chart.axis.CategoryLabelPositions.UP_45
        );
        
        ChartPanel panel = new ChartPanel(chart);
        chartPanel.add(panel, BorderLayout.CENTER);
    }
    
    // 3. Stock Actual
    private void showCurrentStock() throws SQLException {
        List<StockView> stocks = stockService.findAllWithDetails();
        
        // Calcular stock actual por producto
        Map<String, Double> currentStock = new HashMap<>();
        
        for (StockView s : stocks) {
            String productKey = s.getProductName();
            double quantity = s.getQuantity().doubleValue();
            
            if (s.getAction().equals("in")) {
                currentStock.put(productKey, currentStock.getOrDefault(productKey, 0.0) + quantity);
            } else {
                currentStock.put(productKey, currentStock.getOrDefault(productKey, 0.0) - quantity);
            }
        }
        
        // Crear dataset
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, Double> entry : currentStock.entrySet()) {
            dataset.addValue(entry.getValue(), "Stock", entry.getKey());
        }
        
        // Crear gráfica
        JFreeChart chart = ChartFactory.createBarChart(
            "Stock Actual por Producto",
            "Producto",
            "Cantidad en Stock",
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        );
        
        customizeChart(chart);
        
        CategoryPlot plot = chart.getCategoryPlot();
        plot.getDomainAxis().setCategoryLabelPositions(
            org.jfree.chart.axis.CategoryLabelPositions.UP_45
        );
        
        ChartPanel panel = new ChartPanel(chart);
        chartPanel.add(panel, BorderLayout.CENTER);
    }
    
    // 4. Entradas vs Salidas (Pie Chart)
    private void showInVsOut() throws SQLException {
        List<StockView> stocks = stockService.findAllWithDetails();
        
        int entradas = 0;
        int salidas = 0;
        
        for (StockView s : stocks) {
            if (s.getAction().equals("in")) {
                entradas++;
            } else {
                salidas++;
            }
        }
        
        // Crear dataset
        DefaultPieDataset dataset = new DefaultPieDataset();
        dataset.setValue("Entradas (" + entradas + ")", entradas);
        dataset.setValue("Salidas (" + salidas + ")", salidas);
        
        // Crear gráfica
        JFreeChart chart = ChartFactory.createPieChart(
            "Distribucion de Movimientos: Entradas vs Salidas",
            dataset,
            true,
            true,
            false
        );
        
        customizeChart(chart);
        
        ChartPanel panel = new ChartPanel(chart);
        chartPanel.add(panel, BorderLayout.CENTER);
    }
    
    // 5. Movimientos por Bodega
    private void showMovementsByWarehouse() throws SQLException {
        List<StockView> stocks = stockService.findAllWithDetails();
        
        // Agrupar por bodega y tipo de movimiento
        Map<Integer, Integer> warehouseIn = new HashMap<>();
        Map<Integer, Integer> warehouseOut = new HashMap<>();
        
        for (StockView s : stocks) {
            int warehouseId = s.getWarehouseId();
            
            if (s.getAction().equals("in")) {
                warehouseIn.put(warehouseId, warehouseIn.getOrDefault(warehouseId, 0) + 1);
            } else {
                warehouseOut.put(warehouseId, warehouseOut.getOrDefault(warehouseId, 0) + 1);
            }
        }
        
        // Crear dataset
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        Set<Integer> allWarehouses = new HashSet<>();
        allWarehouses.addAll(warehouseIn.keySet());
        allWarehouses.addAll(warehouseOut.keySet());
        
        for (Integer wh : allWarehouses) {
            dataset.addValue(warehouseIn.getOrDefault(wh, 0), "Entradas", "Bodega " + wh);
            dataset.addValue(warehouseOut.getOrDefault(wh, 0), "Salidas", "Bodega " + wh);
        }
        
        // Crear gráfica apilada
        JFreeChart chart = ChartFactory.createStackedBarChart(
            "Movimientos por Bodega",
            "Bodega",
            "Cantidad de Movimientos",
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        );
        
        customizeChart(chart);
        
        ChartPanel panel = new ChartPanel(chart);
        chartPanel.add(panel, BorderLayout.CENTER);
    }

    


    private void customizeChart(JFreeChart chart){
        
        chart.setBackgroundPaint(Color.WHITE);

        if(chart.getPlot() instanceof CategoryPlot){
            CategoryPlot plot = (CategoryPlot) chart.getPlot();
            plot.setBackgroundPaint(Color.WHITE);
            plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
            plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        }else if(chart.getPlot() instanceof PiePlot){
            PiePlot plot = (PiePlot) chart.getPlot();
            plot.setBackgroundPaint(Color.WHITE);
            
        }
    }

    private void customizeLineChart(JFreeChart chart) {
        chart.setBackgroundPaint(Color.WHITE);
        
        CategoryPlot plot = (CategoryPlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(new Color(200, 200, 200));
        plot.setDomainGridlinePaint(new Color(200, 200, 200));
        plot.setOutlineVisible(true);
        plot.setOutlinePaint(Color.BLACK);
        
        // Mejorar el renderer de líneas
        org.jfree.chart.renderer.category.LineAndShapeRenderer renderer = 
            (org.jfree.chart.renderer.category.LineAndShapeRenderer) plot.getRenderer();
        
        // Hacer las líneas más gruesas
        renderer.setDefaultStroke(new java.awt.BasicStroke(3.0f));
        
        // Mostrar puntos en cada dato
        renderer.setDefaultShapesVisible(true);
        renderer.setDefaultShapesFilled(true);
        
        // Agregar valores numéricos en cada punto
        renderer.setDefaultItemLabelsVisible(true);
        renderer.setDefaultItemLabelFont(new Font("SansSerif", Font.PLAIN, 10));
        renderer.setDefaultItemLabelPaint(Color.BLACK);
        renderer.setDefaultItemLabelGenerator(
            new org.jfree.chart.labels.StandardCategoryItemLabelGenerator(
                "{2}", // {0}=serie, {1}=categoría, {2}=valor
                java.text.NumberFormat.getInstance()
            )
        );
        
        // Colores diferentes para cada producto (hasta 10 productos)
        Color[] colors = {
            new Color(102, 126, 234),  // Azul
            new Color(219, 111, 48),   // Naranja
            new Color(40, 167, 69),    // Verde
            new Color(220, 53, 69),    // Rojo
            new Color(255, 193, 7),    // Amarillo
            new Color(23, 162, 184),   // Cyan
            new Color(108, 117, 125),  // Gris
            new Color(111, 66, 193),   // Púrpura
            new Color(232, 62, 140),   // Rosa
            new Color(32, 201, 151)    // Verde agua
        };
        
        // Aplicar colores
        for (int i = 0; i < chart.getCategoryPlot().getDataset().getRowCount() && i < colors.length; i++) {
            renderer.setSeriesPaint(i, colors[i]);
            renderer.setSeriesStroke(i, new java.awt.BasicStroke(3.0f));
        }
        
        // Personalizar leyenda
        chart.getLegend().setFrame(org.jfree.chart.block.BlockBorder.NONE);
        chart.getLegend().setBackgroundPaint(new Color(240, 240, 240));
        chart.getLegend().setItemFont(new Font("SansSerif", Font.PLAIN, 12));
        chart.getLegend().setPadding(10, 10, 10, 10);
        
        // Personalizar ejes
        org.jfree.chart.axis.CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 11));
        domainAxis.setCategoryLabelPositions(
            org.jfree.chart.axis.CategoryLabelPositions.UP_45
        );
        
        org.jfree.chart.axis.NumberAxis rangeAxis = (org.jfree.chart.axis.NumberAxis) plot.getRangeAxis();
        rangeAxis.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 11));
        rangeAxis.setStandardTickUnits(org.jfree.chart.axis.NumberAxis.createIntegerTickUnits());
        
        // Agregar zoom y pan
        chart.setNotify(true);
    }
}

