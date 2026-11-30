package com.rytways.specifications;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.DispatchReportTracking;

public class DispatchOrderReportSpecification {

	public static Specification<DispatchReportTracking> ordFromDate(LocalDate purchaseDate) {
		return (root, query, builder) -> purchaseDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("ccDate"), purchaseDate);
	}

	public static Specification<DispatchReportTracking> ordTillDate(LocalDate purchaseDate) {
		return (root, query, builder) -> purchaseDate == null ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("ccDate"), purchaseDate);
	}
	public static Specification<DispatchReportTracking> PurchaseFromDate(LocalDate purchaseDate) {
		return (root, query, builder) -> purchaseDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("purchaseDate"), purchaseDate);
	}

	public static Specification<DispatchReportTracking> PurchaseToDate(LocalDate purchaseDate) {
		return (root, query, builder) -> purchaseDate == null ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("purchaseDate"), purchaseDate);
	}

	public static Specification<DispatchReportTracking> unit(String unit) {
		return (root, query, builder) -> unit == null ? builder.conjunction() : builder.equal(root.get("unit"), unit);
	}

	public static Specification<DispatchReportTracking> product(Long productId) {
		return (root, query, builder) -> productId == null ? builder.conjunction()
				: builder.equal(root.get("productId"), productId);
	}

	public static Specification<DispatchReportTracking> dealerDirectCustomerId(Long dealerDirectCustomer) {
		return (root, query, builder) -> dealerDirectCustomer == null ? builder.conjunction()
				: builder.equal(root.get("dealerDirectCustomer"), dealerDirectCustomer);
	}

	public static Specification<DispatchReportTracking> customerId(Long customer) {
		return (root, query, builder) -> customer == null ? builder.conjunction()
				: builder.equal(root.get("customer"), customer);
	}

	public static Specification<DispatchReportTracking> status(String status) {
		return (root, query, builder) -> status == null ? builder.conjunction()
				: builder.equal(root.get("status"), status);
	}
}
