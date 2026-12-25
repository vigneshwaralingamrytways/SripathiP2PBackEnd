package com.rytways.specifications;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.CoDetail;

public class CoDetailSpecification {

	public static Specification<CoDetail> productQuality(String productQuality) {
		return (root, query, builder) -> productQuality == null ? builder.conjunction()
				: builder.like(builder.lower(root.get("productQuality")), "%" + productQuality.toLowerCase() + "%");
	}

	public static Specification<CoDetail> gsm(BigDecimal gsm) {
		return (root, query, builder) -> gsm == null ? builder.conjunction() : builder.equal(root.get("gsm"), gsm);
	}

	public static Specification<CoDetail> sizeA(BigDecimal sizeA) {
		return (root, query, builder) -> sizeA == null ? builder.conjunction()
				: builder.equal(root.get("sizeA"), sizeA);
	}

	public static Specification<CoDetail> sizeB(BigDecimal sizeB) {
		return (root, query, builder) -> sizeB == null ? builder.conjunction()
				: builder.equal(root.get("sizeB"), sizeB);
	}

	public static Specification<CoDetail> itemStatus(String status) {
		return (root, query, builder) -> (status == null || status.trim().isEmpty()) ? builder.conjunction()
				: builder.equal(root.get("status"), status);
	}

	public static Specification<CoDetail> excludeCancelledAndClosed() {
		return (root, query, builder) -> builder.and(
				builder.notEqual(builder.coalesce(root.get("status"), ""), "Cancelled"),
				builder.notEqual(builder.coalesce(root.get("status"), ""), "Closed"));
	}

	public static Specification<CoDetail> balanceQtyGreaterThanZeroPointOne() {
//		return (root, query, builder) -> builder.greaterThan(root.get("balanceQty"), BigDecimal.ZERO);
		return (root, query, builder) -> builder.greaterThanOrEqualTo(root.get("balanceQty"), new BigDecimal("0.1"));
	}
	public static Specification<CoDetail> balanceQtyGreaterThanZero() {
		return (root, query, builder) -> builder.greaterThanOrEqualTo(root.get("balanceQty"), BigDecimal.ZERO);
//		return (root, query, builder) -> builder.greaterThanOrEqualTo(root.get("balanceQty"), new BigDecimal("0.1"));
	}

	public static Specification<CoDetail> unit(String unit) {
		return (root, query, builder) -> unit == null ? builder.conjunction() : builder.equal(root.get("unit"), unit);
	}

	public static Specification<CoDetail> orderType(String orderType) {
		return (root, query, builder) -> {
			if (orderType == null || orderType.isEmpty()) {
				return builder.conjunction();
			}

			return builder.equal(root.join("coHdr").get("orderType"), orderType);
		};
	}
	public static Specification<CoDetail> orderTypeLike(String orderType) {
		return (root, query, builder) -> {
			if (orderType == null || orderType.trim().isEmpty()) {
				return builder.conjunction();
			}

			return builder.like(
				builder.lower(root.join("coHdr").get("orderType")),
				"%" + orderType.trim().toLowerCase() + "%"
			);
		};
	}

	public static Specification<CoDetail> orderDateBetween(LocalDate fromDate, LocalDate toDate) {
		return (root, query, builder) -> {

			if (fromDate == null && toDate == null) {
				return builder.conjunction();
			}

			if (fromDate != null && toDate != null) {
				return builder.between(root.join("coHdr").get("purchaseDate"), fromDate, toDate);
			}

			if (fromDate != null) {
				return builder.greaterThanOrEqualTo(root.join("coHdr").get("purchaseDate"), fromDate);
			}

			return builder.lessThanOrEqualTo(root.join("coHdr").get("purchaseDate"), toDate);
		};
	}

	public static Specification<CoDetail> PODateBetween(LocalDate fromDate, LocalDate toDate) {
		return (root, query, builder) -> {

			if (fromDate == null && toDate == null) {
				return builder.conjunction();
			}

			if (fromDate != null && toDate != null) {
				return builder.between(root.get("coHdr").get("purchaseDate"), fromDate, toDate);
			}

			if (fromDate != null) {
				return builder.greaterThanOrEqualTo(root.get("coHdr").get("purchaseDate"), fromDate);
			}

			return builder.lessThanOrEqualTo(root.get("coHdr").get("purchaseDate"), toDate);
		};
	}

	public static Specification<CoDetail> orderStatusIn() {
		return (root, query, builder) -> root.get("coHdr").get("orderStatusId").in(4L, 6L, 7L);
	}

	public static Specification<CoDetail> orderStatusId(Long orderStatusId) {
		return (root, query, builder) -> orderStatusId == null ? builder.conjunction()
				: builder.equal(root.join("coHdr").get("orderStatusId"), orderStatusId);
	}

	public static Specification<CoDetail> ccDateBetween(LocalDate fromDate, LocalDate toDate) {
		return (root, query, builder) -> {
			if (fromDate == null && toDate == null) {
				return builder.conjunction();
			}
			if (fromDate != null && toDate != null) {
				return builder.between(root.get("ccDate"), fromDate, toDate);
			}
			if (fromDate != null) {
				return builder.greaterThanOrEqualTo(root.get("ccDate"), fromDate);
			}
			return builder.lessThanOrEqualTo(root.get("ccDate"), toDate);
		};
	}

	public static Specification<CoDetail> companyId(Long companyId) {
		return (root, query, builder) -> companyId == null ? builder.conjunction()
				: builder.equal(root.join("coHdr").get("companyId"), companyId);
	}

	public static Specification<CoDetail> orderId(String orderId) {
		return (root, query, builder) -> {
			if (orderId == null || orderId.trim().isEmpty()) {
				return builder.conjunction();
			}
			return builder.equal(root.join("coHdr").get("orderId"), orderId);
		};
	}
	

}
