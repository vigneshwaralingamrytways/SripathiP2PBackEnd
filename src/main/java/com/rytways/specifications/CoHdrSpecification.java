package com.rytways.specifications;

import java.time.LocalDate;
import java.util.List;

import javax.persistence.criteria.Join;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Subquery;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.CoDetail;
import com.rytways.model.CoHdr;

public class CoHdrSpecification {

	public static Specification<CoHdr> ordFromDate(LocalDate purchaseDate) {
		return (root, query, builder) -> purchaseDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("purchaseDate"), purchaseDate);
	}

	public static Specification<CoHdr> ordTillDate(LocalDate purchaseDate) {
		return (root, query, builder) -> purchaseDate == null ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("purchaseDate"), purchaseDate);
	}

	public static Specification<CoHdr> customer(Long customer) {
		return (root, query, builder) -> customer == null ? builder.conjunction()
				: builder.equal(root.get("customer"), customer);
	}

	public static Specification<CoHdr> dealerDirectCustomer(Long dealerDirectCustomer) {
		return (root, query, builder) -> dealerDirectCustomer == null ? builder.conjunction()
				: builder.equal(root.get("dealerDirectCustomer"), dealerDirectCustomer);
	}

	public static Specification<CoHdr> orderStatusId(Long orderStatusId) {
		return (root, query, builder) -> orderStatusId == null ? builder.conjunction()
				: builder.equal(root.get("orderStatusId"), orderStatusId);
	}

	public static Specification<CoHdr> orderStatusNotEqual(Long orderStatusId) {
		return (root, query, cb) -> cb.notEqual(root.get("orderStatusId"), orderStatusId);
	}

	public static Specification<CoHdr> dealerDirectCustomerIn(List<Long> dealerAndSubIds) {
		return (root, query, builder) -> root.get("dealerDirectCustomer").in(dealerAndSubIds);
	}

	public static Specification<CoHdr> unit(String unit) {
		return (root, query, builder) -> {
			if (unit == null) {
				return builder.conjunction();
			}
			Join<CoHdr, CoDetail> coDetailsJoin = root.join("coDetails");
			Subquery<Long> subquery = query.subquery(Long.class);
			Root<CoDetail> subRoot = subquery.from(CoDetail.class);
			subquery.select(builder.min(subRoot.get("rowId")));
			subquery.where(builder.equal(subRoot.get("coHdr"), root));
			return builder.and(builder.equal(coDetailsJoin.get("rowId"), subquery),
					builder.equal(coDetailsJoin.get("unit"), unit));
		};
	}

	public static Specification<CoHdr> userType(String userType) {
		return (root, query, builder) -> userType == null ? builder.conjunction()
				: builder.equal(root.get("userType"), userType);
	}

	public static Specification<CoHdr> orderType(String orderType) {
		return (root, query, builder) -> orderType == null ? builder.conjunction()
				: builder.equal(root.get("orderType"), orderType);
	}

	public static Specification<CoHdr> productCategory(Long productCategoryId) {
		return (root, query, builder) -> productCategoryId == null ? builder.conjunction()
				: builder.equal(root.get("productCategoryId"), productCategoryId);
	}

	public static Specification<CoHdr> orderStatusIds(List<Long> orderStatusIds) {
		return (root, query, cb) -> {
			if (orderStatusIds == null || orderStatusIds.isEmpty()) {
				return cb.conjunction(); // no filter
			}
			return root.get("orderStatusId").in(orderStatusIds);
		};
	}
}
