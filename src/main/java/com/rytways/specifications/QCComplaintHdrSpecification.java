package com.rytways.specifications;

import java.time.LocalDate;
import java.util.List;

import javax.persistence.criteria.Join;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.ComplaintWorkFlowDetail;
import com.rytways.model.InvoiceHdr;
import com.rytways.model.QcComplaintHdr;
import com.rytways.model.UserProductCategoryMapping;

public class QCComplaintHdrSpecification {

	public static Specification<QcComplaintHdr> ordFromDate(LocalDate complaintDate) {
		return (root, query, builder) -> complaintDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("complaintDate"), complaintDate);
	}

	public static Specification<QcComplaintHdr> ordTillDate(LocalDate complaintDate) {
		return (root, query, builder) -> complaintDate == null ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("complaintDate"), complaintDate);
	}

	public static Specification<QcComplaintHdr> customer(Long customer) {
		return (root, query, builder) -> {
			if (customer == null)
				return builder.conjunction();
			return builder.equal(root.join("invoiceHdr").get("customer"), customer);
		};
	}

	public static Specification<QcComplaintHdr> dealerDirectCustomer(Long dealerDirectCustomer) {
		return (root, query, builder) -> {
			if (dealerDirectCustomer == null)
				return builder.conjunction();
			return builder.equal(root.join("invoiceHdr").get("dealerDirectCustomer"), dealerDirectCustomer);
		};
	}

	public static Specification<QcComplaintHdr> orderStatusId(Long complaintStatusId) {
		return (root, query, builder) -> complaintStatusId == null ? builder.conjunction()
				: builder.equal(root.get("complaintStatusId"), complaintStatusId);
	}

	public static Specification<QcComplaintHdr> dealerDirectCustomerIn(List<Long> dealerAndSubIds) {
		return (root, query, builder) -> root.join("invoiceHdr").get("dealerDirectCustomer").in(dealerAndSubIds);
	}

	public static Specification<QcComplaintHdr> workflowAccess(String departmentId, String userId, String roleId) {

		return (root, query, builder) -> {

			// Main join
			Join<QcComplaintHdr, InvoiceHdr> invoiceJoin = root.join("invoiceHdr");

			// Separate roots (NOT Join)
			Root<ComplaintWorkFlowDetail> wf = query.from(ComplaintWorkFlowDetail.class);
			Root<UserProductCategoryMapping> upcm = query.from(UserProductCategoryMapping.class);

			// Link by productCategoryId
			Predicate productMatch1 = builder.equal(wf.get("productCategoryId"), invoiceJoin.get("productCategoryId"));

			Predicate productMatch2 = builder.equal(upcm.get("productCategoryId"),
					invoiceJoin.get("productCategoryId"));

			// Active workflow
			Predicate active = builder.isTrue(wf.get("active"));

			// Status match
			Predicate statusMatch = builder.equal(root.get("complaintStatusId"), wf.get("showStatusId"));

			// Department match
			Predicate deptMatch = builder.like(builder.concat(builder.concat(",", wf.get("departmentId")), ","),
					"%," + departmentId + ",%");

			// User mapping match
			Predicate userMappingMatch = builder.like(builder.concat(builder.concat(",", upcm.get("userId")), ","),
					"%," + userId + ",%");

			// Workflow type
			Predicate userWise = builder.and(builder.equal(wf.get("workFlowType"), "USER_WISE"),
					builder.like(builder.concat(builder.concat(",", wf.get("userId")), ","), "%," + userId + ",%"));

			Predicate roleWise = builder.and(builder.equal(wf.get("workFlowType"), "ROLE_WISE"),
					builder.like(builder.concat(builder.concat(",", wf.get("roleId")), ","), "%," + roleId + ",%"));

			query.distinct(true); // IMPORTANT

			return builder.and(productMatch1, productMatch2, active, statusMatch, deptMatch, userMappingMatch,
					builder.or(userWise, roleWise));
		};
	}

	public static Specification<QcComplaintHdr> natureOfComplaint(Long natureOfComplaintId) {
		return (root, query, builder) -> natureOfComplaintId == null ? builder.conjunction()
				: builder.equal(root.get("natureOfComplaintId"), natureOfComplaintId);
	}

	public static Specification<QcComplaintHdr> productId(Long productId) {
		return (root, query, builder) -> productId == null ? builder.conjunction()
				: builder.equal(root.get("productId"), productId);
	}

	public static Specification<QcComplaintHdr> unit(List<String> units) {
		return (root, query, builder) -> root.join("invoiceHdr").get("unit").in(units);
	}

}
