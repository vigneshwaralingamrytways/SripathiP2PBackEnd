package com.rytways.specifications;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.DeliveryNoteHdr;
import com.rytways.model.ExportInvoiceHdr;

public class ExportInvoiceHdrSpecification {

	public static Specification<ExportInvoiceHdr> ordFromDate(LocalDate invoiceDate) {
		return (root, query, builder) -> invoiceDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("invoiceDate"), invoiceDate);
	}

	public static Specification<ExportInvoiceHdr> ordTillDate(LocalDate invoiceDate) {
		return (root, query, builder) -> invoiceDate == null ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("invoiceDate"), invoiceDate);
	}

	public static Specification<ExportInvoiceHdr> customer(Long customer) {
		return (root, query, builder) -> customer == null ? builder.conjunction()
				: builder.equal(root.get("customer"), customer);
	}

	public static Specification<ExportInvoiceHdr> dealerDirectCustomer(Long dealerDirectCustomer) {
		return (root, query, builder) -> dealerDirectCustomer == null ? builder.conjunction()
				: builder.equal(root.get("dealerDirectCustomer"), dealerDirectCustomer);
	}

	public static Specification<ExportInvoiceHdr> orderStatusId(Long orderStatusId) {
		return (root, query, builder) -> orderStatusId == null ? builder.conjunction()
				: builder.equal(root.get("exportInvoiceStatusId"), orderStatusId);
	}

	public static Specification<ExportInvoiceHdr> orderStatusNotEqual(Long orderStatusId) {
		return (root, query, cb) -> cb.notEqual(root.get("exportInvoiceStatusId"), orderStatusId);
	}

	public static Specification<ExportInvoiceHdr> dealerDirectCustomerIn(List<Long> dealerAndSubIds) {
		return (root, query, builder) -> root.get("dealerDirectCustomer").in(dealerAndSubIds);
	}
}
