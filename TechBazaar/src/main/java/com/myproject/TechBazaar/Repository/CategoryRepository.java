package com.myproject.TechBazaar.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.myproject.TechBazaar.Model.Categories;

public interface CategoryRepository extends JpaRepository<Categories, Long>{

	boolean existsByCategoryName(String categoryName);

}
