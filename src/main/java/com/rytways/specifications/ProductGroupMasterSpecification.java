package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.ProductGroupMaster;

public class ProductGroupMasterSpecification {

	public static Specification<ProductGroupMaster> groupName(String groupName) {
		return (root, query, builder) -> groupName == null ? builder.conjunction()
				: builder.like(builder.lower(root.get("groupName")), "%" + groupName.toLowerCase() + "%");
	}
}
