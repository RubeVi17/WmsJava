package dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ProductView {
    private int id;
    private int productId;
    private String sku;
    private String name;
    private String description;
    private String unityCode;
    private String unityName;
    private BigDecimal cost;
    private BigDecimal price;
    private BigDecimal currentStock;
    private int status;
    private LocalDateTime createdAt;
    public ProductView(){
    }

    public ProductView(int productId, String sku, String name, String description, String unityCode, String unityName, BigDecimal cost, BigDecimal price, BigDecimal currentStock, int status){
        this.productId = productId;
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.unityCode = unityCode;
        this.unityName = unityName;
        this.cost = cost;
        this.price = price;
        this.currentStock = currentStock;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }


    // Obtener datos
    public int getId() { return id; }
    public int getProductId(){ return productId; }
    public String getSku(){ return sku; }
    public String getName(){ return name; }
    public String getDescription(){ return description; }
    public String getUnityCode(){ return unityCode; }
    public String getUnityName(){ return unityName; }
    public BigDecimal getCost(){ return cost; }
    public BigDecimal getPrice(){ return price; }
    public BigDecimal getCurrentStock(){ return currentStock; }
    public int getStatus(){ return status; }
    public LocalDateTime getCreatedAt(){ return createdAt; }

    public String getDisplayName() {
        return "[" + sku + "] " + name;
    }

    public String getStockDisplay() {
        return String.format("%,.2f", currentStock);
    }

    public String getPriceDisplay() {
        return String.format("$%,.2f", price);
    }

    public String getCostDisplay() {
        return String.format("$%,.2f", cost);
    }

    public String getStatusDisplay() {
        return status == 1 ? "Activo" : "Inactivo";
    }

    public String getUnityDisplay() {
        return String.format("%s (%s)", unityName, unityCode);
    }

    // Establecer datos

    public void setId(int id) { this.id = id; }
    public void setProductId(int productId){ this.productId = productId; }
    public void setSku(String sku){ this.sku = sku; }
    public void setName(String name){ this.name = name; }
    public void setDescription(String description){ this.description = description; }
    public void setUnityCode(String unityCode){ this.unityCode = unityCode; }
    public void setUnityName(String unityName){ this.unityName = unityName; }
    public void setCost(BigDecimal cost){ this.cost = cost; }
    public void setPrice(BigDecimal price){ this.price = price; }
    public void setCurrentStock(BigDecimal currentStock){ this.currentStock = currentStock; }
    public void setStatus(int status){ this.status = status; }
    public void setCreatedAt(LocalDateTime createdAt){ this.createdAt = createdAt; }

}
