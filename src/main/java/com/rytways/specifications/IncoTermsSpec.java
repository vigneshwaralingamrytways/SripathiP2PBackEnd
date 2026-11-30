package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.IncoTermsMaster;

public class IncoTermsSpec {

	public static Specification<IncoTermsMaster> incoTermsLike(String incoTerms) {
        return (root, query, builder) -> 
            incoTerms == null || incoTerms.isEmpty() ? 
                builder.conjunction() :
                builder.like(builder.lower(root.get("incoTerms")),
                    "%" + incoTerms.toLowerCase() + "%");
    }
}
