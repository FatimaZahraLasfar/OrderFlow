package org.fzl.orderservice.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class OrderEntity {
    @Id private String id;
    private String customerId;
    private LocalDate orderDate;
    private LocalDate deliveryDate;
    private String deliveryAddress;
    @Enumerated(EnumType.STRING) private OrderStatus status;
    private BigDecimal totalAmount;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id")
    private List<OrderLineEntity> lines = new ArrayList<>();

    // Getters and Setters
    public String getId(){return id;} public void setId(String id){this.id=id;}
    public String getCustomerId(){return customerId;} public void setCustomerId(String c){this.customerId=c;}
    public LocalDate getOrderDate(){return orderDate;} public void setOrderDate(LocalDate d){this.orderDate=d;}
    public LocalDate getDeliveryDate(){return deliveryDate;} public void setDeliveryDate(LocalDate d){this.deliveryDate=d;}
    public String getDeliveryAddress(){return deliveryAddress;} public void setDeliveryAddress(String a){this.deliveryAddress=a;}
    public OrderStatus getStatus(){return status;} public void setStatus(OrderStatus s){this.status=s;}
    public BigDecimal getTotalAmount(){return totalAmount;} public void setTotalAmount(BigDecimal t){this.totalAmount=t;}
    public List<OrderLineEntity> getLines(){return lines;} public void setLines(List<OrderLineEntity> l){this.lines=l;}
}