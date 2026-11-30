package com.rytways.specifications;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.CoDetailTransaction;

public class CoDetailTransactionSpecification {
	
	public static Specification<CoDetailTransaction> fromDate(LocalDate purchaseDate) {
		return (root, query, builder) -> purchaseDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.join("coHdr").get("purchaseDate"), purchaseDate);
	}

	public static Specification<CoDetailTransaction> toDate(LocalDate purchaseDate) {
		return (root, query, builder) -> purchaseDate == null ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.join("coHdr").get("purchaseDate"), purchaseDate);
	}
	
	public static Specification<CoDetailTransaction> productQuality(String productQuality) {
		return (root, query, builder) -> productQuality == null ? builder.conjunction()
				: builder.like(builder.lower(root.get("productQuality")), "%" + productQuality.toLowerCase() + "%");
	}

	public static Specification<CoDetailTransaction> gsm(BigDecimal gsm) {
		return (root, query, builder) -> gsm == null ? builder.conjunction() : builder.equal(root.get("gsm"), gsm);
	}

	public static Specification<CoDetailTransaction> sizeA(BigDecimal sizeA) {
		return (root, query, builder) -> sizeA == null ? builder.conjunction()
				: builder.equal(root.get("sizeA"), sizeA);
	}
	
	public static Specification<CoDetailTransaction> cancelled(boolean isCancelled) {
		return (root, query, builder) ->builder.equal(root.get("isCancelled"), isCancelled);
	}

	public static Specification<CoDetailTransaction> sizeB(BigDecimal sizeB) {
		return (root, query, builder) -> sizeB == null ? builder.conjunction()
				: builder.equal(root.get("sizeB"), sizeB);
	}

	public static Specification<CoDetailTransaction> itemStatus(String status) {
		return (root, query, builder) -> status == null ? builder.conjunction()
				: builder.equal(root.get("status"), status);
	}

	public static Specification<CoDetailTransaction> unit(String unit) {
		return (root, query, builder) -> unit == null ? builder.conjunction() : builder.equal(root.get("unit"), unit);
	}

	public static Specification<CoDetailTransaction> orderType(String orderType) {
		return (root, query, builder) -> {
			if (orderType == null || orderType.isEmpty()) {
				return builder.conjunction();
			}

			return builder.equal(root.join("coHdr").get("orderType"), orderType);
		};
	}
}
