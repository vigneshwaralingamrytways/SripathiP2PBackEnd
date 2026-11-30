package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.PriceListNameMaster;

public class PriceListNameSpecification {

	public static Specification<PriceListNameMaster> regionName(String regionName) {
		return (root, query, builder) -> regionName == null ? builder.conjunction()
				: builder.equal(root.get("region"), regionName);
	}

	public static Specification<PriceListNameMaster> priceListName(String priceListName) {
		return (root, query, builder) -> priceListName == null ? builder.conjunction()
				: builder.equal(root.get("priceListName"), priceListName);
	}
}
