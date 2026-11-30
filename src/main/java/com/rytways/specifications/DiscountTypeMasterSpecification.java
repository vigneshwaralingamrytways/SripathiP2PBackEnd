package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.DiscountTypeMaster;

public class DiscountTypeMasterSpecification {

	 public static Specification<DiscountTypeMaster> discountType(String discountType) {
	        return (root, query, builder) ->
	        discountType == null ?
	                        builder.conjunction() :
	                        builder.equal(root.get("discountType"), discountType);
	    }
}
