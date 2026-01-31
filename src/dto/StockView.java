package dto;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDateTime;

public class StockView {
    private int id;
    private int productId;
    private String productName;
    private String productSku;
    private int warehouseId;
    private String warehouseName;
    private BigDecimal quantity;
    private String action;
    private String referenceType;
    private int referenceId;
    private String flowStage;
    private String flowStageName;
    private LocalDateTime createdAt;
    private BigDecimal currentStock;
    private static final DecimalFormat quantityFormat = new DecimalFormat("#,##0.00");

    public StockView(){}

    // Obtener datos
    public int getId() { return id; }
    public int getProductId(){ return productId; }
    public String getProductName(){ return productName; }
    public String getProductSku(){ return productSku; }
    public int getWarehouseId(){ return warehouseId; }
    public String getWarehouseName(){ return warehouseName; }
    public BigDecimal getQuantity(){ return quantity; }
    public String getAction(){ return action; }
    public String getReferenceType(){ return referenceType; }
    public int getReferenceId(){ return referenceId; }
    public String getFlowStage(){ return flowStage; }
    public String getFlowStageName(){ return flowStageName; }
    public BigDecimal getCurrentStock(){ return currentStock; }
    public LocalDateTime getCreatedAt(){ return createdAt; }

    public String getCreatedAtDisplay() {
        // Formatear la fecha y hora como dd/MM/yyyy HH:mm
        return createdAt.getDayOfMonth() + "/" + createdAt.getMonthValue() + "/" + createdAt.getYear() + " " +
               String.format("%02d", createdAt.getHour()) + ":" + String.format("%02d", createdAt.getMinute());
    }

    public String getProductDisplayName() {
        return productName + " (" + productSku + ")";
    }

    public String getQuantityDisplay() {
        return (action.equals("in") ? "+" : "-") + quantityFormat.format(quantity);
    }

    // Establecer datos
    public void setId(int id) { this.id = id; }
    public void setProductId(int productId){ this.productId = productId; }
    public void setProductName(String productName){ this.productName = productName; }
    public void setProductSku(String productSku){ this.productSku = productSku; }
    public void setWarehouseId(int warehouseId){ this.warehouseId = warehouseId; }
    public void setWarehouseName(String warehouseName){ this.warehouseName = warehouseName; }
    public void setQuantity(BigDecimal quantity){ this.quantity = quantity; }
    public void setAction(String action){ this.action = action; }
    public void setReferenceType(String referenceType){ this.referenceType = referenceType; }
    public void setReferenceId(int referenceId){ this.referenceId = referenceId; }
    public void setFlowStage(String flowStage){ this.flowStage = flowStage; }
    public void setFlowStageName(String flowStageName){ this.flowStageName = flowStageName; }
    public void setCurrentStock(BigDecimal currentStock){ this.currentStock = currentStock; }
    public void setCreatedAt(LocalDateTime createdAt){ this.createdAt = createdAt; }
}
