package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.PaymentTermsForCO;

public class PaymentTermsForCoSpecification {

	public static Specification<PaymentTermsForCO> paymentTerms(String paymentTerms) {
		return (root, query, builder) -> paymentTerms == null ? builder.conjunction()
				: builder.like(builder.lower(root.get("paymentTerms")), "%" + paymentTerms.toLowerCase() + "%");
	}
	
//	public static Specification<PaymentTermsForCO> productCategoryId(Long productCategoryId) {
//		  return (root, query, builder) ->
//		  productCategoryId == null ?
//                builder.conjunction() :
//                builder.equal(root.get("productCategoryId"), productCategoryId);
//	}

	public static Specification<PaymentTermsForCO> orderType(String orderType) {
		 return (root, query, builder) ->
		 orderType == null ?
               builder.conjunction() :
               builder.equal(root.get("orderType"), orderType);
	}
}
