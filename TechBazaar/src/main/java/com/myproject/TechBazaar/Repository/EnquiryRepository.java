package com.myproject.TechBazaar.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.myproject.TechBazaar.Model.Enquiry;


public interface EnquiryRepository extends JpaRepository<Enquiry, Long> {

	List<Enquiry> findTop5ByOrderByEnquiryDateDesc();

    // If your Enquiry has primary key of type Long
	
}
