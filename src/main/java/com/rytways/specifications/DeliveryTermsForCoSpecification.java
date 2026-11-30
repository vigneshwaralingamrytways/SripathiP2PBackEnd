package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.DeliveryTermsForCO;

public class DeliveryTermsForCoSpecification {

	public static Specification<DeliveryTermsForCO> deliveryTerms(String deliveryTerms) {
		return (root, query, builder) -> deliveryTerms == null ? builder.conjunction()
				: builder.like(builder.lower(root.get("deliveryTerms")), "%" + deliveryTerms.toLowerCase() + "%");
	}
	
	public static Specification<DeliveryTermsForCO> orderType(String orderType) {
		 return (root, query, builder) ->
		 orderType == null ?
              builder.conjunction() :
              builder.equal(root.get("orderType"), orderType);
	}
}
