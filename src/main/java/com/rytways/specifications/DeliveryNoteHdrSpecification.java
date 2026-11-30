package com.rytways.specifications;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.DeliveryNoteHdr;

public class DeliveryNoteHdrSpecification {

	public static Specification<DeliveryNoteHdr> ordFromDate(LocalDate deliveryDate) {
		return (root, query, builder) -> deliveryDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("deliveryDate"), deliveryDate);
	}

	public static Specification<DeliveryNoteHdr> ordTillDate(LocalDate deliveryDate) {
		return (root, query, builder) -> deliveryDate == null ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("deliveryDate"), deliveryDate);
	}

	public static Specification<DeliveryNoteHdr> customer(Long customer) {
		return (root, query, builder) -> customer == null ? builder.conjunction()
				: builder.equal(root.get("customer"), customer);
	}

	public static Specification<DeliveryNoteHdr> dealerDirectCustomer(Long dealerDirectCustomer) {
		return (root, query, builder) -> dealerDirectCustomer == null ? builder.conjunction()
				: builder.equal(root.get("dealerDirectCustomer"), dealerDirectCustomer);
	}

	public static Specification<DeliveryNoteHdr> orderStatusId(Long orderStatusId) {
		return (root, query, builder) -> orderStatusId == null ? builder.conjunction()
				: builder.equal(root.get("exportInvoiceStatusId"), orderStatusId);
	}

	public static Specification<DeliveryNoteHdr> UnitFind(String unit) {
		return (root, query, builder) -> unit == null ? builder.conjunction()
				: builder.equal(root.get("unit"), unit);
	}

	public static Specification<DeliveryNoteHdr> orderStatusNotEqual(Long orderStatusId) {
		return (root, query, cb) -> cb.notEqual(root.get("exportInvoiceStatusId"), orderStatusId);
	}

	public static Specification<DeliveryNoteHdr> dealerDirectCustomerIn(List<Long> dealerAndSubIds) {
		return (root, query, builder) -> root.get("dealerDirectCustomer").in(dealerAndSubIds);
	}

	public static Specification<DeliveryNoteHdr> productCategry(Long productCategoryId) {
		return (root, query, builder) -> productCategoryId == null ? builder.conjunction()
				: builder.equal(root.get("productCategoryId"), productCategoryId);
	}

//	public static Specification<DeliveryNoteHdr> company(int companyId) {
//		return (root, query, builder) -> companyId > 0 ? builder.conjunction()
//				: builder.equal(root.get("companyId"), companyId);
//	}

	public static Specification<DeliveryNoteHdr> billTo(String billTo) {
		return (root, query, builder) -> billTo == null ? builder.conjunction()
				: builder.equal(root.get("billTo"), billTo);
	}

	public static Specification<DeliveryNoteHdr> orderStatus(String exportOrderStatus) {
		return (root, query, builder) -> exportOrderStatus == null ? builder.conjunction()
				: builder.equal(root.get("exportOrderStatus"), exportOrderStatus);	
	}
}
