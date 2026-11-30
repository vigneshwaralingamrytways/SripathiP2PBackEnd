package com.rytways.specifications;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.CoDetail;
import com.rytways.model.SoDetail;

public class NewSoDetailSpecifictation {

	public static Specification<SoDetail> unit(String unit) {
		return (root, query, builder) -> unit == null ? builder.conjunction() : builder.equal(root.get("unit"), unit);
	}

	public static Specification<SoDetail> quality(String productQuality) {
		return (root, query, builder) -> productQuality == null ? builder.conjunction()
				: builder.equal(root.get("productQuality"), productQuality);
	}

	public static Specification<SoDetail> gsm(BigDecimal gsm) {
		return (root, query, builder) -> gsm == null ? builder.conjunction() : builder.equal(root.get("gsm"), gsm);
	}

	public static Specification<SoDetail> orderDateBetween(LocalDate fromDate, LocalDate toDate) {
		return (root, query, builder) -> {

			if (fromDate == null && toDate == null) {
				return builder.conjunction();
			}

			if (fromDate != null && toDate != null) {
				return builder.between(root.join("soHdr").get("purchaseDate"), fromDate, toDate);
			}

			if (fromDate != null) {
				return builder.greaterThanOrEqualTo(root.join("soHdr").get("purchaseDate"), fromDate);
			}

			return builder.lessThanOrEqualTo(root.join("soHdr").get("purchaseDate"), toDate);
		};
	}
}
