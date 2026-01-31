package services;

import models.Stock;
import database.Database;
import dto.StockView;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StockService {

    public Stock create(Stock stock) throws SQLException {
        String sql = "INSERT INTO warehouses_logs (warehouse_id, product_id, quantity, action, reference_type, reference_id, flow_stage) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try(Connection conn = Database.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, stock.getWarehouseId());
            stmt.setInt(2, stock.getProductId());
            stmt.setBigDecimal(3, stock.getQuantity());
            stmt.setString(4, stock.getAction());
            stmt.setString(5, stock.getReferenceType());
            stmt.setInt(6, stock.getReferenceId());
            stmt.setString(7, stock.getFlowStage());

            int affectedRows = stmt.executeUpdate();

            if(affectedRows == 0){
                throw new SQLException("Error al crear el registro de stock, no se afectaron filas.");
            }

            try(ResultSet generatedKeys = stmt.getGeneratedKeys()){
                if(generatedKeys.next()){
                    stock.setId(generatedKeys.getInt(1));
                }
            }

            System.out.println("Registro de stock creado con exito para el producto ID: " + stock.getProductId());
            return stock;
        }
    }

    public List<Stock> findByProductId(int productId) throws SQLException {
        String sql = "SELECT * FROM warehouses_logs WHERE product_id = ?";
        List<Stock> stocks = new ArrayList<>();

        try(Connection conn = Database.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);

            try(ResultSet rs = stmt.executeQuery()){
                while(rs.next()){
                    stocks.add(mapResultSetToStock(rs));
                }
            }
        }

        return stocks;
    }

    public List<Stock> findAll() throws SQLException {
        String sql = "SELECT * FROM warehouses_logs";
        List<Stock> stocks = new ArrayList<>();

        try(Connection conn = Database.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()) {

            while(rs.next()){
                stocks.add(mapResultSetToStock(rs));
            }
        }

        return stocks;
    }

    public List<StockView> findAllWithDetails() throws SQLException {
        String sql = "SELECT " +
                 "wl.id, " +
                 "wl.product_id, " +
                 "p.name as product_name, " +
                 "p.sku as product_code, " +
                 "wl.warehouse_id, " +
                 "wl.quantity, " +
                 "wl.action, " +
                 "wl.reference_type, " +
                 "wl.reference_id, " +
                 "wl.flow_stage, " +
                 "wl.created_at, " +
                 "w.name as warehouse_name, " +
                 "ci.label as flow_stage_name " +
                 "FROM warehouses_logs wl " +
                 "INNER JOIN products_variants p ON wl.product_id = p.id " +
                 "LEFT JOIN warehouses w ON wl.warehouse_id = w.id " +
                 "LEFT JOIN catalogs_items ci ON wl.flow_stage = ci.code " +
                 "ORDER BY wl.created_at DESC";

        List<StockView> stockViews = new ArrayList<>();

        try(Connection conn = Database.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()) {

            while(rs.next()){
                StockView stockView = new StockView();
                stockView.setId(rs.getInt("id"));
                stockView.setProductId(rs.getInt("product_id"));
                stockView.setProductName(rs.getString("product_name"));
                stockView.setProductSku(rs.getString("product_code"));
                stockView.setWarehouseId(rs.getInt("warehouse_id"));
                stockView.setQuantity(rs.getBigDecimal("quantity"));
                stockView.setAction(rs.getString("action"));
                stockView.setReferenceType(rs.getString("reference_type"));
                stockView.setReferenceId(rs.getInt("reference_id"));
                stockView.setFlowStage(rs.getString("flow_stage"));
                stockView.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                stockView.setWarehouseName(rs.getString("warehouse_name"));
                stockView.setFlowStageName(rs.getString("flow_stage_name"));

                stockViews.add(stockView);
            }
        }
        return stockViews;
    }

    private Stock mapResultSetToStock(ResultSet rs) throws SQLException {
        Stock stock = new Stock();
        stock.setId(rs.getInt("id"));
        stock.setProductId(rs.getInt("product_id"));
        stock.setWarehouseId(rs.getInt("warehouse_id"));
        stock.setQuantity(rs.getBigDecimal("quantity"));
        stock.setAction(rs.getString("action"));
        stock.setReferenceType(rs.getString("reference_type"));
        stock.setReferenceId(rs.getInt("reference_id"));
        stock.setFlowStage(rs.getString("flow_stage"));
        stock.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return stock;
    }

}