package com.myproject.TechBazaar.Model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class AddToCart {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	
	@ManyToOne
	@JoinColumn(nullable=false)
	private AllUsers user;
	
	@ManyToOne
	@JoinColumn(nullable=false)
	private Products product;
	private long quantity;
	private double pricePerUnit;
	private double totalPrice;
	private LocalDateTime addedDate;
	
	@Enumerated(EnumType.STRING)
	private CartStatus status;
	
	
	public enum CartStatus{
		Active, Ordered, Removed
	}


	public long getId() {
		return id;
	}


	public void setId(long id) {
		this.id = id;
	}


	public AllUsers getUser() {
		return user;
	}


	public void setUser(AllUsers user) {
		this.user = user;
	}


	public Products getProduct() {
		return product;
	}


	public void setProduct(Products product) {
		this.product = product;
	}


	public long getQuantity() {
		return quantity;
	}


	public void setQuantity(long quantity) {
		this.quantity = quantity;
	}


	public double getPricePerUnit() {
		return pricePerUnit;
	}


	public void setPricePerUnit(double pricePerUnit) {
		this.pricePerUnit = pricePerUnit;
	}


	public double getTotalPrice() {
		return totalPrice;
	}


	public void setTotalPrice(double totalPrice) {
		this.totalPrice = totalPrice;
	}


	public LocalDateTime getAddedDate() {
		return addedDate;
	}


	public void setAddedDate(LocalDateTime addedDate) {
		this.addedDate = addedDate;
	}


	public CartStatus getStatus() {
		return status; 
	}


	public void setStatus(CartStatus status) {
		this.status = status;
	}
	
	

}