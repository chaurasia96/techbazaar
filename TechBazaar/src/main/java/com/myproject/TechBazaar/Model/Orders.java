package com.myproject.TechBazaar.Model;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Orders {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
 private long id;
 @Column(nullable = false)
 private String productName;
 @Column(nullable = false)
 private int quantity; 
 @Column(nullable = false)
 private int discount;
 @Column(nullable = false)
 private String paymentId;
 @Column(nullable = false)
 private String orderId;
 @Column(nullable =false )
 private double pricePerUnit;
 @Column(nullable = false)
 private double finalPrice;
 @Column(nullable = false)
 private String category;
 public long getId() {
	return id;
}

public void setId(long id) {
	this.id = id;
}

public String getProductName() {
	return productName;
}

public void setProductName(String productName) {
	this.productName = productName;
}

public int getQuantity() {
	return quantity;
}

public void setQuantity(int quantity) {
	this.quantity = quantity;
}

public int getDiscount() {
	return discount;
}

public void setDiscount(int discount) {
	this.discount = discount;
}

public String getPaymentId() {
	return paymentId;
}

public void setPaymentId(String paymentId) {
	this.paymentId = paymentId;
}

public String getOrderId() {
	return orderId;
}

public void setOrderId(String orderId) {
	this.orderId = orderId;
}

public double getPricePerUnit() {
	return pricePerUnit;
}

public void setPricePerUnit(double pricePerUnit) {
	this.pricePerUnit = pricePerUnit;
}

public double getFinalPrice() {
	return finalPrice;
}

public void setFinalPrice(double finalPrice) {
	this.finalPrice = finalPrice;
}

public String getCategory() {
	return category;
}

public void setCategory(String category) {
	this.category = category;
}

public String getDescription() {
	return description;
}

public void setDescription(String description) {
	this.description = description;
}

public AllUsers getSeller() {
	return seller;
}

public void setSeller(AllUsers seller) {
	this.seller = seller;
}

public AllUsers getUsers() {
	return users;
}

public void setUsers(AllUsers users) {
	this.users = users;
}

public List<String> getImages() {
	return images;
}

public void setImages(List<String> images) {
	this.images = images;
}



@Column(length=10000)
 private String description;
 @ManyToOne
 @JoinColumn(nullable = false)
 private AllUsers seller;
 @ManyToOne
 @JoinColumn(nullable = false)
 private AllUsers users;
 
 private LocalDateTime deliveryDate;
 
 private LocalDateTime orderDate;
 
 @ElementCollection
 private List<String> images;

 @Enumerated(EnumType.STRING)
 private OrderStatus status;
 
 
 
 public enum OrderStatus{
	 CONFIRMED,DELIVERED,DISPATCHED,OUT_FOR_DELIVERED,CANCELLED
 }

 public OrderStatus getStatus() {
	return status;
 }

 public void setStatus(OrderStatus status) {
	this.status = status;
 }

 public LocalDateTime getDeliveryDate() {
	return deliveryDate;
 }

 public void setDeliveryDate(LocalDateTime deliveryDate) {
	this.deliveryDate = deliveryDate;
 }

 public LocalDateTime getOrderDate() {
	return orderDate;
 }

 public void setOrderDate(LocalDateTime orderDate) {
	this.orderDate = orderDate;
 }

}