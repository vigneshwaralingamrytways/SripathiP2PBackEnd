package com.rytways.specifications;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.SoHdrOld;

public class SoHdrSpecs {

	public static Specification<SoHdrOld> ordFromDate(LocalDate purchaseDate) {
        return (root, query, builder) ->
                purchaseDate == null ?
                        builder.conjunction() :
                        builder.greaterThanOrEqualTo(root.get("poDate"), purchaseDate);
    }

    public static Specification<SoHdrOld> ordTillDate(LocalDate purchaseDate) {
        return (root, query, builder) ->
                purchaseDate == null ?
                        builder.conjunction() :
                        builder.lessThanOrEqualTo(root.get("poDate"), purchaseDate);
    }

    public static Specification<SoHdrOld> unitNameEquals(String unit) {
        return (root, query, builder) ->
                unit == null ?
                        builder.conjunction() :
                        builder.equal(root.get("unit"), unit);
    }

    public static Specification<SoHdrOld> byUnitsContains(List<String> units) {
        return (root, query, builder) ->
                root.get("unit").in(units);
    }

    public static Specification<SoHdrOld> userIdEquals(Integer createdBy) {
        return (root, query, builder) ->
                createdBy == null ?
                        builder.conjunction() :
                        builder.equal(root.get("createdBy"), createdBy);
    }


    public static Specification<SoHdrOld> notCancelledOrDeleted() {
        return (root, query, builder) ->
                builder.and(
                        builder.notEqual(root.get("orderStatusId"), 3),
                        builder.notEqual(root.get("orderStatusId"), 5)
                );
    }
}
