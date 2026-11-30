package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.PortOfLoading;

public class PortOfLoadingSpec {
	public static Specification<PortOfLoading> portOfLoadingLike(String portOfLoading) {
		return (root, query, builder) -> portOfLoading == null || portOfLoading.isEmpty() ? builder.conjunction()
				: builder.like(builder.lower(root.get("portOfLoading")), "%" + portOfLoading.toLowerCase() + "%");
	}
}
