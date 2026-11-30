package com.rytways.specifications;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.PriceListMasters;

public class PriceListMasterSpecification {

	public static Specification<PriceListMasters> productCategoryId(Long productCategoryId) {
		return (root, query, builder) -> productCategoryId == null ? builder.conjunction()
				: builder.equal(root.get("productCategoryId"), productCategoryId);
	}

	public static Specification<PriceListMasters> regionName(String regionName) {
		return (root, query, builder) -> regionName == null ? builder.conjunction()
				: builder.equal(root.get("regionName"), regionName);
	}
	
	public static Specification<PriceListMasters> priceStatus(String priceStatus) {
		return (root, query, builder) -> priceStatus == null ? builder.conjunction()
				: builder.equal(root.get("priceStatus"), priceStatus);
	}
	public static Specification<PriceListMasters> priceStatusNotEqual(String priceStatus) {
	    return (root, query, builder) -> priceStatus == null ? builder.conjunction()
	            : builder.notEqual(root.get("priceStatus"), priceStatus);
	}

	public static Specification<PriceListMasters> fromDate(LocalDate fromDate) {
		 return (root, query, builder) ->
		 fromDate == null ?
                 builder.conjunction() :
                 builder.greaterThanOrEqualTo(root.get("validFrom"), fromDate);
	}

	public static Specification<PriceListMasters> toDate(LocalDate toDate) {
		 return (root, query, builder) ->
		 toDate == null ?
                 builder.conjunction() :
                 builder.lessThanOrEqualTo(root.get("validTo"), toDate);
	}
}
