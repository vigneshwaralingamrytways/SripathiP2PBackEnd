package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.PortOfDischarge;

public class PortOfDischargeSpec {

	public static Specification<PortOfDischarge> portOfDischargeLike(String portOfDischarge) {

		return (root, query, builder) -> portOfDischarge == null || portOfDischarge.isEmpty() ? builder.conjunction()
				: builder.like(builder.lower(root.get("portOfDischarge")), "%" + portOfDischarge.toLowerCase() + "%");
	}
}