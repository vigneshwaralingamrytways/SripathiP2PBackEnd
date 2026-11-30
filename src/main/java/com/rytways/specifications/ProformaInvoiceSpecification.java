package com.rytways.specifications;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.ProformaInvoiceHdr;

public class ProformaInvoiceSpecification {

	public static Specification<ProformaInvoiceHdr> ordFromDate(LocalDate proformaDate) {
		return (root, query, builder) -> proformaDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("proformaDate"), proformaDate);
	}

	public static Specification<ProformaInvoiceHdr> ordTillDate(LocalDate proformaDate) {
		return (root, query, builder) -> proformaDate == null ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("proformaDate"), proformaDate);
	}

	public static Specification<ProformaInvoiceHdr> customer(Long customer) {
		return (root, query, builder) -> customer == null ? builder.conjunction()
				: builder.equal(root.get("customer"), customer);
	}

	public static Specification<ProformaInvoiceHdr> dealerDirectCustomer(Long dealerDirectCustomer) {
		return (root, query, builder) -> dealerDirectCustomer == null ? builder.conjunction()
				: builder.equal(root.get("dealerDirectCustomer"), dealerDirectCustomer);
	}

	public static Specification<ProformaInvoiceHdr> orderStatusId(Long orderStatusId) {
		return (root, query, builder) -> orderStatusId == null ? builder.conjunction()
				: builder.equal(root.get("exportInvoiceStatusId"), orderStatusId);
	}

	public static Specification<ProformaInvoiceHdr> orderStatusNotEqual(Long orderStatusId) {
		return (root, query, cb) -> cb.notEqual(root.get("exportInvoiceStatusId"), orderStatusId);
	}

	public static Specification<ProformaInvoiceHdr> dealerDirectCustomerIn(List<Long> dealerAndSubIds) {
		return (root, query, builder) -> root.get("dealerDirectCustomer").in(dealerAndSubIds);
	}

	public static Specification<ProformaInvoiceHdr> unit(String unit) {
		return (root, query, builder) -> unit == null ? builder.conjunction() : builder.equal(root.get("unit"), unit);
	}
}
