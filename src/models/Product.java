package models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Product {
    private int id;
    private int productId;
    private String sku;
    private String name;
    private String description;
    private String unityCode;
    private String unityName;
    private BigDecimal cost;
    private BigDecimal price;
    private int status;
    private LocalDateTime createdAt;
    public Product(){
    }

    public Product(int productId, String sku, String name, String description, String unityCode, String unityName, BigDecimal cost, BigDecimal price, int status){
        this.productId = productId;
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.unityCode = unityCode;
        this.unityName = unityName;
        this.cost = cost;
        this.price = price;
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
    public int getStatus(){ return status; }
    public LocalDateTime getCreatedAt(){ return createdAt; }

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
    public void setStatus(int status){ this.status = status; }
    public void setCreatedAt(LocalDateTime createdAt){ this.createdAt = createdAt; }


    @Override
    public String toString() {
        return String.format("Product[id=%d, productId=%d, sku=%s, name=%s, description=%s, unityCode=%s, unityName=%s, cost=%.2f, price=%.2f, status=%d, createdAt=%s]", 
                id, productId, sku, name, description, unityCode, unityName, cost, price, status, createdAt);
    }
}
