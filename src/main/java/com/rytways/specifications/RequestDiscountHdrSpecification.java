package com.rytways.specifications;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.CustomerMaster;
import com.rytways.model.RequestDiscountHeader;

public class RequestDiscountHdrSpecification {

	public static Specification<RequestDiscountHeader> ordFromDate(LocalDate fromDate) {
		return (root, query, builder) -> fromDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("requestDate"), fromDate);
	}

	public static Specification<RequestDiscountHeader> ordTillDate(LocalDate toDate) {
		return (root, query, builder) -> toDate == null ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("requestDate"), toDate);
	}

	public static Specification<RequestDiscountHeader> validBasedOnToDate(LocalDate applicableToDate) {
		return (root, query, builder) -> applicableToDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("applicableToDate"), applicableToDate);
	}

	public static Specification<RequestDiscountHeader> validForOrderDates(List<LocalDate> dates) {
		return (root, query, builder) -> {

			if (dates == null || dates.isEmpty()) {
				return builder.conjunction();
			}

			// Build OR conditions
			return builder.or(dates.stream()
					.map(date -> builder.and(builder.lessThanOrEqualTo(root.get("applicableFromDate"), date),
							builder.greaterThanOrEqualTo(root.get("applicableToDate"), date)))
					.toArray(javax.persistence.criteria.Predicate[]::new));
		};
	}

	public static Specification<RequestDiscountHeader> customer(Long customer) {
		return (root, query, builder) -> customer == null ? builder.conjunction()
				: builder.equal(root.get("customer"), customer);
	}

	public static Specification<RequestDiscountHeader> dealerDirectCustomer(Long dealerDirectCustomer) {
		return (root, query, builder) -> dealerDirectCustomer == null ? builder.conjunction()
				: builder.equal(root.get("dealerDirectCustomer"), dealerDirectCustomer);
	}

	public static Specification<RequestDiscountHeader> discountStatus(Long requestDiscountStatusId) {
		return (root, query, builder) -> requestDiscountStatusId == null ? builder.conjunction()
				: builder.equal(root.get("requestDiscountStatusId"), requestDiscountStatusId);
	}

	public static Specification<RequestDiscountHeader> discountApprovalStatus(Long requestDiscountApprovalStatusId) {
		return (root, query, builder) -> requestDiscountApprovalStatusId == null ? builder.conjunction()
				: builder.equal(root.get("requestDiscountApprovalStatusId"), requestDiscountApprovalStatusId);
	}

	public static Specification<RequestDiscountHeader> userId(int userId) {
		return (root, query, builder) -> {
			if (userId <= 0) {
				return builder.conjunction();
			}
			// Join RequestDiscountHeader -> dealers (CustomerMaster)
			Join<RequestDiscountHeader, CustomerMaster> dealerJoin = root.join("dealers", JoinType.LEFT);
			return builder.equal(dealerJoin.get("userId"), userId);
		};
	}

	public static Specification<RequestDiscountHeader> CustomerIdIn(Set<Long> customerIds) {
		return (root, query, builder) -> {
			if (customerIds == null || customerIds.isEmpty()) {
				return builder.conjunction();
			}
			return root.get("dealerDirectCustomer").in(customerIds);
		};
	}

	public static Specification<RequestDiscountHeader> productCategory(Long productCategoryId) {
		return (root, query, builder) -> productCategoryId == null ? builder.conjunction()
				: builder.equal(root.get("productCategoryId"), productCategoryId);
	}
}
