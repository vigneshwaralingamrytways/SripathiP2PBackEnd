package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.WeighBridgeDetails;

public class WeighBridgeSpecification {

	public static Specification<WeighBridgeDetails> invoiceNoLike(String invoiceNo) {
		return (root, query, builder) -> invoiceNo == null || invoiceNo == "" ? builder.conjunction()
				: builder.like(builder.lower(root.get("invoiceNo")), "%" + invoiceNo.toLowerCase() + "%");
	}
}
