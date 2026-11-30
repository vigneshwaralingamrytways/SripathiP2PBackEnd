package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.CurrencyMaster;

public class CurrencyMasterSpecification {

	public static Specification<CurrencyMaster> currencyNameSearch(String currencyName) {
		return (root, query, builder) -> currencyName == null ? builder.conjunction()
				: builder.like(builder.lower(root.get("currencyName")), "%" + currencyName.toLowerCase() + "%");
	}
	
}
