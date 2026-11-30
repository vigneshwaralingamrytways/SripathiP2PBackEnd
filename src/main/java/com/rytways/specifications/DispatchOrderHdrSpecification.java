package com.rytways.specifications;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.DispatchOrderHdr;

public class DispatchOrderHdrSpecification {

	public static Specification<DispatchOrderHdr> dispatchFromDate(LocalDate dispatchDate) {
		return (root, query, builder) -> dispatchDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("dispatchDate"), dispatchDate);
	}

	public static Specification<DispatchOrderHdr> dispatchTillDate(LocalDate dispatchDate) {
		return (root, query, builder) -> dispatchDate == null ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("dispatchDate"), dispatchDate);
	}

	public static Specification<DispatchOrderHdr> dispatchNo(String dispatchNo) {
		return (root, query, builder) -> dispatchNo == null || dispatchNo.trim().isEmpty() ? builder.conjunction()
				: builder.like(builder.lower(root.get("dispatchNo")), "%" + dispatchNo.trim().toLowerCase() + "%");
	}

	public static Specification<DispatchOrderHdr> customerId(Long customerMasterId) {
		return (root, query, builder) -> customerMasterId == null ? builder.conjunction()
				: builder.equal(root.get("customerMasterId"), customerMasterId);
	}

	public static Specification<DispatchOrderHdr> vehicleTypeId(Long vehicleTypeId) {
		return (root, query, builder) -> vehicleTypeId == null ? builder.conjunction()
				: builder.equal(root.get("vehicleTypeId"), vehicleTypeId);
	}

	public static Specification<DispatchOrderHdr> unit(String unit) {
		return (root, query, builder) -> unit == null || unit.trim().isEmpty() ? builder.conjunction()
				: builder.equal(root.get("unit"), unit.trim());
	}
}