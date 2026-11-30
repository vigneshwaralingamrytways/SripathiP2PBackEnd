package com.rytways.specifications;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.RfqHdr;

public class RfqHdrSpecification {

	public static Specification<RfqHdr> ordFromDate(LocalDate rfqDate) {
		return (root, query, builder) -> rfqDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("rfqDate"), rfqDate);
	}

	public static Specification<RfqHdr> ordTillDate(LocalDate rfqDate) {
		return (root, query, builder) -> rfqDate == null ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("rfqDate"), rfqDate);
	}

	public static Specification<RfqHdr> customer(Long customer) {
		return (root, query, builder) -> customer == null ? builder.conjunction()
				: builder.equal(root.get("customer"), customer);
	}

	public static Specification<RfqHdr> dealerDirectCustomer(Long dealerDirectCustomer) {
		return (root, query, builder) -> dealerDirectCustomer == null ? builder.conjunction()
				: builder.equal(root.get("dealerDirectCustomer"), dealerDirectCustomer);
	}

	public static Specification<RfqHdr> orderStatusId(Long orderStatusId) {
		return (root, query, builder) -> orderStatusId == null ? builder.conjunction()
				: builder.equal(root.get("exportInvoiceStatusId"), orderStatusId);
	}

	public static Specification<RfqHdr> orderStatusNotEqual(Long orderStatusId) {
		return (root, query, cb) -> cb.notEqual(root.get("exportInvoiceStatusId"), orderStatusId);
	}

	public static Specification<RfqHdr> dealerDirectCustomerIn(List<Long> dealerAndSubIds) {
		return (root, query, builder) -> root.get("dealerDirectCustomer").in(dealerAndSubIds);
	}

	public static Specification<RfqHdr> unit(String unit) {
		return (root, query, builder) -> unit == null ? builder.conjunction() : builder.equal(root.get("unit"), unit);
	}
}
