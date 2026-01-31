package services;

import models.Product;
import dto.ProductView;
import database.Database;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductService {
    
    public Product create(Product product) throws SQLException {
        String sql = "INSERT INTO products_variants (product_id, sku, name, description, unity_code, unity_name, cost, price, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, product.getProductId());
            stmt.setString(2, product.getSku());
            stmt.setString(3, product.getName());
            stmt.setString(4, product.getDescription());
            stmt.setString(5, product.getUnityCode());
            stmt.setString(6, product.getUnityName());
            stmt.setBigDecimal(7, product.getCost());
            stmt.setBigDecimal(8, product.getPrice());
            stmt.setInt(9, product.getStatus());

            int affectedRows = stmt.executeUpdate();

            if(affectedRows == 0){
                throw new SQLException("Error al crear el producto, no se afectaron filas.");
            }

            try(ResultSet generatedKeys = stmt.getGeneratedKeys()){
                if(generatedKeys.next()){
                    product.setId(generatedKeys.getInt(1));
                }
            }

            System.out.println("Producto creado con exito: " + product.getName());
            return product;
        }
    }

    public Product findById(int id) throws SQLException{
        String sql = "SELECT * FROM products_variants WHERE id = ?";

        try(Connection conn = Database.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)){
            
            stmt.setInt(1, id);

            try(ResultSet rs = stmt.executeQuery()){
                if(rs.next()){
                    return mapResultSetToProduct(rs);
                }
            }

        }

        return null;
    }


    public <T>  T findByCode(String code, Class<T> type) throws SQLException{
        String sql = "SELECT * FROM products_variants WHERE sku = ?";

        try(Connection conn = Database.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setString(1, code);

            try(ResultSet rs = stmt.executeQuery()){
                if(rs.next()){
                    if(type == Product.class){
                        return type.cast(mapResultSetToProduct(rs));
                    } else if(type == ProductView.class){
                        ProductView pv = new ProductView();
                        pv.setId(rs.getInt("id"));
                        pv.setProductId(rs.getInt("product_id"));
                        pv.setSku(rs.getString("sku"));
                        pv.setName(rs.getString("name"));
                        pv.setDescription(rs.getString("description"));
                        pv.setUnityCode(rs.getString("unity_code"));
                        pv.setUnityName(rs.getString("unity_name"));
                        pv.setCost(rs.getBigDecimal("cost"));
                        pv.setPrice(rs.getBigDecimal("price"));
                        pv.setStatus(rs.getInt("status"));
                        pv.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                        return type.cast(pv);
                    }
                }
            }
        }

        return null;
    }


    public List<ProductView> findAll() throws SQLException{
        List<ProductView> products = new ArrayList<>();
        String sql = "SELECT "+
                     "pv.*, " +
                     "wl.current_stock " +
                     "FROM products_variants pv"+
                     " LEFT JOIN (" +
                        "SELECT product_id, SUM(" +
                        "CASE WHEN action = 'in' THEN quantity " +
                        "WHEN action = 'out' THEN -quantity " +
                        "ELSE 0 END) AS current_stock " +
                        "FROM warehouses_logs " +
                        "GROUP BY product_id " +
                     ") wl ON pv.id = wl.product_id";


        try(Connection conn = Database.getConnection(); Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)){
            
            while(rs.next()){
                ProductView pv = new ProductView();
                pv.setId(rs.getInt("id"));
                pv.setProductId(rs.getInt("product_id"));
                pv.setSku(rs.getString("sku"));
                pv.setName(rs.getString("name"));
                pv.setDescription(rs.getString("description"));
                pv.setUnityCode(rs.getString("unity_code"));
                pv.setUnityName(rs.getString("unity_name"));
                pv.setCost(rs.getBigDecimal("cost"));
                pv.setPrice(rs.getBigDecimal("price"));
                pv.setCurrentStock(rs.getBigDecimal("current_stock") != null ? rs.getBigDecimal("current_stock") : BigDecimal.ZERO);
                pv.setStatus(rs.getInt("status"));
                pv.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                products.add(pv);
            }
        }

        return products;
    }
    
    public void delete(int productId) throws SQLException {
        String sql = "DELETE FROM products_variants WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, productId);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Producto no encontrado");
            }
            
            System.out.println("✓ Producto eliminado #" + productId);
        }
    }

    public void update(Product product) throws SQLException {
        String sql = "UPDATE products_variants SET product_id = ?, sku = ?, name = ?, description = ?, unity_code = ?, unity_name = ?, cost = ?, price = ?, status = ? WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, product.getProductId());
            stmt.setString(2, product.getSku());
            stmt.setString(3, product.getName());
            stmt.setString(4, product.getDescription());
            stmt.setString(5, product.getUnityCode());
            stmt.setString(6, product.getUnityName());
            stmt.setBigDecimal(7, product.getCost());
            stmt.setBigDecimal(8, product.getPrice());
            stmt.setInt(9, product.getStatus());
            stmt.setInt(10, product.getId());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Error al actualizar el producto, no se afectaron filas.");
            }

            System.out.println("✓ Producto actualizado: " + product.getName());
        }
    }



    private Product mapResultSetToProduct(ResultSet rs) throws SQLException{
        Product product = new Product();
        product.setId(rs.getInt("id"));
        product.setProductId(rs.getInt("product_id"));
        product.setSku(rs.getString("sku"));
        product.setName(rs.getString("name"));
        product.setDescription(rs.getString("description"));
        product.setUnityCode(rs.getString("unity_code"));
        product.setUnityName(rs.getString("unity_name"));
        product.setCost(rs.getBigDecimal("cost"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setStatus(rs.getInt("status"));
        product.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return product;
    }

}
