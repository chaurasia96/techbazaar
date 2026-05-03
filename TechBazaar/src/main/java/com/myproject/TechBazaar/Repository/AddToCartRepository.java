package com.myproject.TechBazaar.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.myproject.TechBazaar.Model.AddToCart;
import com.myproject.TechBazaar.Model.AddToCart.CartStatus;
import com.myproject.TechBazaar.Model.AllUsers;
import com.myproject.TechBazaar.Model.Products;

public interface AddToCartRepository extends JpaRepository<AddToCart, Long> {

	boolean existsByUserAndProductAndStatus(AllUsers user, Products product, CartStatus active);

	List<AddToCart> findByUserAndStatus(AllUsers user, CartStatus active);

}
