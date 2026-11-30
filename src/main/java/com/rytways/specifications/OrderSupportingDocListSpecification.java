package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.OrderSupportingDocList;

public class OrderSupportingDocListSpecification {

	public static Specification<OrderSupportingDocList> orderType(String orderType) {
		return (root, query, cb) -> {
			if (orderType == null || orderType.trim().isEmpty()) {
				return null;
			}
			return cb.equal(root.get("orderType"), orderType);
		};
	}

	public static Specification<OrderSupportingDocList> documentName(String documentName) {
		return (root, query, cb) -> {
			if (documentName == null || documentName.trim().isEmpty()) {
				return null;
			}
			return cb.like(cb.lower(root.get("documentName")), "%" + documentName.toLowerCase() + "%");
		};
	}
}
