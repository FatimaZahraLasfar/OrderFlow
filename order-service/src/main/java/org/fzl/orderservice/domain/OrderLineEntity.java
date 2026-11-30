package org.fzl.orderservice.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_lines")
public class OrderLineEntity {
    @Id private String id;
    private String productId;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal discount;

    // Getters and Setters
    public String getId(){return id;} public void setId(String id){this.id=id;}
    public String getProductId(){return productId;} public void setProductId(String p){this.productId=p;}
    public int getQuantity(){return quantity;} public void setQuantity(int q){this.quantity=q;}
    public BigDecimal getUnitPrice(){return unitPrice;} public void setUnitPrice(BigDecimal u){this.unitPrice=u;}
    public BigDecimal getDiscount(){return discount;} public void setDiscount(BigDecimal d){this.discount=d;}
}