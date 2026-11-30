package com.rytways.specifications;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.CoDetail;
import com.rytways.model.CoHdr;
import com.rytways.model.InvoiceDetail;
import com.rytways.model.InvoiceHdr;

public class InvoiceHdrSpecification {

	public static Specification<InvoiceHdr> ordFromDate(LocalDate invoiceDate) {
		return (root, query, builder) -> invoiceDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("invoiceDate"), invoiceDate);
	}

	public static Specification<InvoiceHdr> ordTillDate(LocalDate invoiceDate) {
		return (root, query, builder) -> invoiceDate == null ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("invoiceDate"), invoiceDate);
	}

	public static Specification<InvoiceHdr> customer(Long customer) {
		return (root, query, builder) -> customer == null ? builder.conjunction()
				: builder.equal(root.get("customer"), customer);
	}

	public static Specification<InvoiceHdr> dealerDirectCustomer(Long dealerDirectCustomer) {
		return (root, query, builder) -> dealerDirectCustomer == null ? builder.conjunction()
				: builder.equal(root.get("dealerDirectCustomer"), dealerDirectCustomer);
	}

	public static Specification<InvoiceHdr> orderStatusId(Long orderStatusId) {
		return (root, query, builder) -> orderStatusId == null ? builder.conjunction()
				: builder.equal(root.get("statusId"), orderStatusId);
	}

	public static Specification<InvoiceHdr> orderStatusNotEqual(Long orderStatusId) {
		return (root, query, cb) -> cb.notEqual(root.get("statusId"), orderStatusId);
	}

	public static Specification<InvoiceHdr> dealerDirectCustomerIn(List<Long> dealerAndSubIds) {
		return (root, query, builder) -> root.get("dealerDirectCustomer").in(dealerAndSubIds);
	}
	public static Specification<InvoiceHdr> companyIdEquals(Integer companyId) {
		return (root, query, builder) -> companyId == null || companyId <= 0 ? builder.conjunction()
				: builder.equal(root.get("companyId"), companyId);
	}
	public static Specification<InvoiceHdr> isExportInvoice() {
		return (root, query, cb) -> {
			query.distinct(true);
			javax.persistence.criteria.Subquery<Long> subquery = query.subquery(Long.class);
			javax.persistence.criteria.Root<InvoiceDetail> detRoot = subquery.from(InvoiceDetail.class);
			javax.persistence.criteria.Root<CoDetail> coDetRoot = subquery.from(CoDetail.class);
			javax.persistence.criteria.Join<CoDetail, CoHdr> coHdrJoin = coDetRoot.join("coHdr");

			subquery.select(detRoot.get("invoiceHdr").get("invoiceId"))
					.where(
							cb.equal(detRoot.get("invoiceHdr").get("invoiceId"), root.get("invoiceId")),
							cb.equal(detRoot.get("rowId"), coDetRoot.get("rowId")),
							coHdrJoin.get("orderType").in("Export-SEZ", "Export-MRH")
					);

			return cb.exists(subquery);
		};
	}

}
