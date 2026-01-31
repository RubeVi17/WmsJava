package models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Stock {
    private int id;
    private int productId;
    private int warehouseId;
    private BigDecimal quantity;
    private String action;
    private String referenceType;
    private int referenceId;
    private String flowStage;
    private LocalDateTime createdAt;

    public Stock(){
    }

    public Stock(int productId, int warehouseId, BigDecimal quantity, String action, String referenceType, int referenceId, String flowStage){
        this.productId = productId;
        this.warehouseId = warehouseId;
        this.quantity = quantity;
        this.action = action;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.flowStage = flowStage;
        this.createdAt = LocalDateTime.now();
    }

    // Obtener datos
    public int getId() { return id; }
    public int getProductId(){ return productId; }
    public int getWarehouseId(){ return warehouseId; }
    public BigDecimal getQuantity(){ return quantity; }
    public String getAction(){ return action; }
    public String getReferenceType(){ return referenceType; }
    public int getReferenceId(){ return referenceId; }
    public String getFlowStage(){ return flowStage; }
    public LocalDateTime getCreatedAt(){ return createdAt; }

    // Establecer datos
    public void setId(int id) { this.id = id; }
    public void setProductId(int productId){ this.productId = productId; }
    public void setWarehouseId(int warehouseId){ this.warehouseId = warehouseId; }
    public void setQuantity(BigDecimal quantity){ this.quantity = quantity; }
    public void setAction(String action){ this.action = action; }
    public void setReferenceType(String referenceType){ this.referenceType = referenceType; }
    public void setReferenceId(int referenceId){ this.referenceId = referenceId; }
    public void setFlowStage(String flowStage){ this.flowStage = flowStage; }
    public void setCreatedAt(LocalDateTime createdAt){ this.createdAt = createdAt; }

}
