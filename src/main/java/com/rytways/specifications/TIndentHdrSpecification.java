package com.rytways.specifications;

import java.time.LocalDateTime;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.mssql.model.TIndentHdr;

public class TIndentHdrSpecification {

	public static Specification<TIndentHdr> ordFromDate(LocalDateTime fromDate) {
		return (root, query, builder) -> fromDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("poDate"), fromDate);
	}

	public static Specification<TIndentHdr> ordTillDate(LocalDateTime toDate) {
		return (root, query, builder) -> toDate == null ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("poDate"), toDate);
	}

	public static Specification<TIndentHdr> customerCode(String customerCode) {
		 return (root, query, builder) ->
		 customerCode == null ?
	                        builder.conjunction() :
	                        builder.equal(root.get("customerCode"), customerCode);
	}

	public static Specification<TIndentHdr> containsSP() {
		return (root, query, criteriaBuilder) ->
        criteriaBuilder.like(criteriaBuilder.upper(root.get("indentNo")), "%SP%");
	}	

	
}
