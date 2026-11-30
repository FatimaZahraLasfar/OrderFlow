package org.fzl.inventoryservice.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {
    @Id private String id;
    private String name;
    private BigDecimal price;
    private int stockQuantity;
    @Enumerated(EnumType.STRING) private ProductStatus status;
    private String categoryId;

    public Product() {}
    public Product(String id, String name, BigDecimal price, int stockQuantity, ProductStatus status, String categoryId) {
        this.id=id; this.name=name; this.price=price; this.stockQuantity=stockQuantity; this.status=status; this.categoryId=categoryId;
    }

    public String getId(){return id;} public void setId(String id){this.id=id;}
    public String getName(){return name;} public void setName(String n){this.name=n;}
    public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal p){this.price=p;}
    public int getStockQuantity(){return stockQuantity;} public void setStockQuantity(int q){this.stockQuantity=q;}
    public ProductStatus getStatus(){return status;} public void setStatus(ProductStatus s){this.status=s;}
    public String getCategoryId(){return categoryId;} public void setCategoryId(String c){this.categoryId=c;}
}