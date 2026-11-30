package com.rytways.specifications;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.DispatchOrderDetails;

public class DispatchOrderDetailsSpecification {

    public static Specification<DispatchOrderDetails> orderFromDate(LocalDate fromDate) {
        return (root, query, builder) -> fromDate == null
                ? builder.conjunction()
                : builder.greaterThanOrEqualTo(root.get("orderDate"), fromDate);
    }

    public static Specification<DispatchOrderDetails> orderTillDate(LocalDate toDate) {
        return (root, query, builder) -> toDate == null
                ? builder.conjunction()
                : builder.lessThanOrEqualTo(root.get("orderDate"), toDate);
    }

    public static Specification<DispatchOrderDetails> dispatchOrderHdrId(Long dispatchOrderHdrId) {
        return (root, query, builder) -> dispatchOrderHdrId == null
                ? builder.conjunction()
                : builder.equal(root.get("dispatchOrderHdrId"), dispatchOrderHdrId);
    }

    public static Specification<DispatchOrderDetails> customerId(Long customerId) {
        return (root, query, builder) -> customerId == null
                ? builder.conjunction()
                : builder.equal(root.get("customerId"), customerId);
    }

    public static Specification<DispatchOrderDetails> poNumber(String poNumber) {
        return (root, query, builder) -> poNumber == null || poNumber.trim().isEmpty()
                ? builder.conjunction()
                : builder.like(
                        builder.lower(root.get("poNumber")),
                        "%" + poNumber.trim().toLowerCase() + "%"
                );
    }

    public static Specification<DispatchOrderDetails> orderId(String orderId) {
        return (root, query, builder) -> orderId == null || orderId.trim().isEmpty()
                ? builder.conjunction()
                : builder.like(
                        builder.lower(root.get("orderId")),
                        "%" + orderId.trim().toLowerCase() + "%"
                );
    }

    public static Specification<DispatchOrderDetails> productId(Long productId) {
        return (root, query, builder) -> productId == null
                ? builder.conjunction()
                : builder.equal(root.get("productId"), productId);
    }

    public static Specification<DispatchOrderDetails> productQuality(String productQuality) {
        return (root, query, builder) -> productQuality == null || productQuality.trim().isEmpty()
                ? builder.conjunction()
                : builder.like(
                        builder.lower(root.get("productQuality")),
                        "%" + productQuality.trim().toLowerCase() + "%"
                );
    }

    public static Specification<DispatchOrderDetails> gsm(BigDecimal gsm) {
        return (root, query, builder) -> gsm == null
                ? builder.conjunction()
                : builder.equal(root.get("gsm"), gsm);
    }

    public static Specification<DispatchOrderDetails> unit(String unit) {
        return (root, query, builder) -> unit == null || unit.trim().isEmpty()
                ? builder.conjunction()
                : builder.equal(root.get("unit"), unit.trim());
    }

    public static Specification<DispatchOrderDetails> complaintRaised(String complaintRaised) {
        return (root, query, builder) -> complaintRaised == null || complaintRaised.trim().isEmpty()
                ? builder.conjunction()
                : builder.equal(root.get("complaintRaised"), complaintRaised.trim());
    }
}