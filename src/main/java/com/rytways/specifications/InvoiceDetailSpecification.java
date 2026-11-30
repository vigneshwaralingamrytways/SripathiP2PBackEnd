package com.rytways.specifications;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.InvoiceDetail;

public class InvoiceDetailSpecification {

	public static Specification<InvoiceDetail> productQuality(String productQuality) {
//		return (root, query, builder) -> productQuality == null ? builder.conjunction()
//				: builder.like(builder.lower(root.get("productQuality")), "%" + productQuality.toLowerCase() + "%");
		return (root, query, builder) -> productQuality == null ? builder.conjunction()
				: builder.equal(root.get("productQuality"), productQuality);
	}

	public static Specification<InvoiceDetail> gsm(BigDecimal gsm) {
		return (root, query, builder) -> gsm == null ? builder.conjunction() : builder.equal(root.get("gsm"), gsm);
	}

	public static Specification<InvoiceDetail> sizeA(BigDecimal sizeA) {
		return (root, query, builder) -> sizeA == null ? builder.conjunction()
				: builder.equal(root.get("sizeA"), sizeA);
	}

	public static Specification<InvoiceDetail> sizeB(BigDecimal sizeB) {
		return (root, query, builder) -> sizeB == null ? builder.conjunction()
				: builder.equal(root.get("sizeB"), sizeB);
	}

	public static Specification<InvoiceDetail> itemStatus(String status) {
		return (root, query, builder) -> status == null ? builder.conjunction()
				: builder.equal(root.get("status"), status);
	}

	public static Specification<InvoiceDetail> unit(String unit) {
		return (root, query, builder) -> unit == null ? builder.conjunction() : builder.equal(root.get("unit"), unit);
	}

	public static Specification<InvoiceDetail> orderDateBetween(LocalDate fromDate, LocalDate toDate) {
		return (root, query, builder) -> {

			if (fromDate == null && toDate == null) {
				return builder.conjunction();
			}

			if (fromDate != null && toDate != null) {
				return builder.between(root.join("invoiceHdr").get("invoiceDate"), fromDate, toDate);
			}

			if (fromDate != null) {
				return builder.greaterThanOrEqualTo(root.join("invoiceHdr").get("invoiceDate"), fromDate);
			}

			return builder.lessThanOrEqualTo(root.join("invoiceHdr").get("invoiceDate"), toDate);
		};
	}

	public static Specification<InvoiceDetail> rowIdNotNull() {
		return (root, query, builder) -> builder.isNotNull(root.get("rowId"));
	}

	public static Specification<InvoiceDetail> cloneInvoiceIdNull() {
		return (root, query, builder) -> builder.isNull(root.join("invoiceHdr").get("cloneInvoiceId"));
	}
}
