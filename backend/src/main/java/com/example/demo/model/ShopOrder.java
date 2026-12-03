package com.example.demo.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="shop_order",uniqueConstraints=@UniqueConstraint(columnNames={"username","request_id"}))
public class ShopOrder {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String username;
 @Column(nullable=false,name="request_id") private String requestId;
 @Column(nullable=false,precision=14,scale=2) private BigDecimal total;
 @Column(nullable=false,length=16000) private String items;
 private Instant createdAt;
 protected ShopOrder(){}
 public ShopOrder(String username,String requestId,BigDecimal total,String items){this.username=username;this.requestId=requestId;this.total=total;this.items=items;this.createdAt=Instant.now();}
 public Long getId(){return id;} public BigDecimal getTotal(){return total;} public String getItems(){return items;}
}
