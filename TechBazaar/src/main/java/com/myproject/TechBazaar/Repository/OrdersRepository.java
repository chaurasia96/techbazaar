package com.myproject.TechBazaar.Repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.myproject.TechBazaar.Model.AllUsers;
import com.myproject.TechBazaar.Model.Orders;
import com.myproject.TechBazaar.Model.Orders.OrderStatus;

public interface OrdersRepository extends JpaRepository<Orders, Long>{

	
	List<Orders> findAllByUsers(AllUsers user);

	List<Orders> findAllBySeller(AllUsers seller);

	Object countBySeller(AllUsers seller);

	Object countBySellerAndStatus(AllUsers seller, OrderStatus delivered);
	
	@Query("SELECT SUM(o.pricePerUnit * o.quantity) FROM Orders o WHERE o.seller.id = :id AND o.status = 'DELIVERED'")
	BigDecimal getTotalRevenueBySellerId(@Param("id") Long sellerId);

	@Query("SELECT SUM(o.pricePerUnit * o.quantity) FROM Orders o WHERE o.seller.id = :id AND o.status = 'DELIVERED' AND MONTH(o.deliveryDate) = MONTH(CURRENT_DATE) AND YEAR(o.deliveryDate) = YEAR(CURRENT_DATE)")
	BigDecimal getCurrentMonthRevenue(@Param("id") Long sellerId);

	@Query("SELECT o.productName FROM Orders o WHERE o.seller.id = :id AND o.status = 'DELIVERED' GROUP BY o.productName ORDER BY SUM(o.quantity) DESC LIMIT 1")
	String getMostOrderedProduct(@Param("id") Long sellerId);
	
	
	// ✅ Monthly Order Counts (Native SQL)
    @Query(value = "SELECT MONTH(o.order_date) AS month, COUNT(*) AS total " +
                   "FROM orders o " +
                   "GROUP BY MONTH(o.order_date) " +
                   "ORDER BY month", nativeQuery = true)
    List<Object[]> getMonthlyOrderStats();

	List<Orders> findTop5BySellerOrderByOrderDateDesc(AllUsers seller);

	long countByStatus(OrderStatus cancelled);
	
}
