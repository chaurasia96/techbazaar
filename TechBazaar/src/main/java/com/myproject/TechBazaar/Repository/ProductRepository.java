package com.myproject.TechBazaar.Repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.myproject.TechBazaar.Model.AllUsers;
import com.myproject.TechBazaar.Model.Products;

public interface ProductRepository extends JpaRepository<Products, Long>{

	List<Products> findAllBySeller(AllUsers seller);

	List<Products> findAllByCategory(String selectedCategory);
	
Object countBySeller(AllUsers seller);
	
	@Query("SELECT SUM(p.pricePerUnit * p.quantity) FROM Products p WHERE p.seller.id = :sellerId AND p.status = 'AVAILABLE'")
	BigDecimal calculateInStockRevenue(@Param("sellerId") Long sellerId);

}
