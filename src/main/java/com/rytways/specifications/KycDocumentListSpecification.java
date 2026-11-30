package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.KycDocumentList;

public class KycDocumentListSpecification {

//	public static Specification<KycDocumentList> customerType(String customerType) {
//	    return (root, query, cb) -> {
//	        if (customerType == null || customerType.trim().isEmpty()) {
//	            return null;
//	        }
//	        return cb.equal(root.get("customerType"), customerType);
//	    };
//	}

	public static Specification<KycDocumentList> fileName(String fileName) {
	    return (root, query, cb) -> {
	        if (fileName == null || fileName.trim().isEmpty()) {
	            return null;
	        }
	        return cb.like(cb.lower(root.get("fileName")), "%" + fileName.toLowerCase() + "%");
	    };
	}	
}
