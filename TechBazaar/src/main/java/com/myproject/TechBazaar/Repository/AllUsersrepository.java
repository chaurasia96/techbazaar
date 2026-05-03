package com.myproject.TechBazaar.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.myproject.TechBazaar.Model.AllUsers;
import com.myproject.TechBazaar.Model.AllUsers.UserRole;

public interface AllUsersrepository extends JpaRepository<AllUsers, Long>{

	boolean existsByEmail(String email);

	AllUsers findByEmail(String email);

	List<AllUsers> findAllByRole(UserRole user);

	Object countByRole(UserRole seller);

}
