package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.CustomerMaster;

public class CustomerSpecification {

	 public static Specification<CustomerMaster> customer(String customerName) {
	        return (root, query, builder) -> 
	            customerName == null 
	                ? builder.conjunction()
	                : builder.like(builder.lower(root.get("customerName")), "%" + customerName.toLowerCase() + "%");
	    }

}
