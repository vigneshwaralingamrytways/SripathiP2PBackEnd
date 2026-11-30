package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.ProductCatalog;

public class ProductMasterSpecification {

	public static Specification<ProductCatalog> unit(String machineName) {
		return (root, query, builder) -> machineName == null ? builder.conjunction()
				: builder.equal(root.get("machineName"), machineName);
	}
	
	public static Specification<ProductCatalog> productCode(String productCode) {
		return (root, query, builder) -> productCode == null ? builder.conjunction()
				: builder.equal(root.get("productCode"), productCode);
	}
}
