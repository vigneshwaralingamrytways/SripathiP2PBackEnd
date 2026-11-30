package com.rytways.specifications;

import java.time.LocalDate;
import java.util.List;

import javax.persistence.criteria.Join;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Subquery;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.CoDetail;
import com.rytways.model.CoHdr;
import com.rytways.model.SoDetail;
import com.rytways.model.SoHdr;

public class NewSoHdrSpecs {

	public static Specification<SoHdr> ordFromDate(LocalDate purchaseDate) {
        return (root, query, builder) ->
                purchaseDate == null ?
                        builder.conjunction() :
                        builder.greaterThanOrEqualTo(root.get("purchaseDate"), purchaseDate);
    }

    public static Specification<SoHdr> ordTillDate(LocalDate purchaseDate) {
        return (root, query, builder) ->
                purchaseDate == null ?
                        builder.conjunction() :
                        builder.lessThanOrEqualTo(root.get("purchaseDate"), purchaseDate);
    }

	public static Specification<SoHdr> customer(Long customer) {
		  return (root, query, builder) ->
		  customer == null ?
                  builder.conjunction() :
                  builder.equal(root.get("customer"), customer);
	}

	public static Specification<SoHdr> dealerDirectCustomer(Long dealerDirectCustomer) {
		 return (root, query, builder) ->
		 dealerDirectCustomer == null ?
                 builder.conjunction() :
                 builder.equal(root.get("dealerDirectCustomer"), dealerDirectCustomer);
	}

	public static Specification<SoHdr> orderStatusId(Long orderStatusId) {
		 return (root, query, builder) ->
		 orderStatusId == null ?
                 builder.conjunction() :
                 builder.equal(root.get("orderStatusId"), orderStatusId);
	}

	public static Specification<SoHdr> orderStatusNotEqual(Long orderStatusId) {
		return (root, query, cb) -> cb.notEqual(root.get("orderStatusId"), orderStatusId);
	}

	public static Specification<SoHdr> dealerDirectCustomerIn(List<Long> dealerAndSubIds) {
		 return (root, query, builder) -> root.get("dealerDirectCustomer").in(dealerAndSubIds);
	}

	public static Specification<SoHdr> unit(String unit) {
		return (root, query, builder) -> {
			if (unit == null) {
				return builder.conjunction();
			}
			Join<SoHdr, SoDetail> soDetailsJoin = root.join("soDetails");
			Subquery<Long> subquery = query.subquery(Long.class);
			Root<SoDetail> subRoot = subquery.from(SoDetail.class);
			subquery.select(builder.min(subRoot.get("rowId")));
			subquery.where(builder.equal(subRoot.get("soHdr"), root));
			return builder.and(builder.equal(soDetailsJoin.get("rowId"), subquery),
					builder.equal(soDetailsJoin.get("unit"), unit));
		};
	}
}
