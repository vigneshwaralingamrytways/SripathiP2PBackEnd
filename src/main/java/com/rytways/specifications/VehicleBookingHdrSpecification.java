package com.rytways.specifications;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.VehicleBookingHdr;

public class VehicleBookingHdrSpecification {

	public static Specification<VehicleBookingHdr> vehicleBookingNo(String vehicleBookingNo) {
		return (root, query, builder) -> vehicleBookingNo == null || vehicleBookingNo.trim().isEmpty()
				? builder.conjunction()
				: builder.like(builder.lower(root.get("vehicleBookingNo")),
						"%" + vehicleBookingNo.trim().toLowerCase() + "%");
	}

	public static Specification<VehicleBookingHdr> bookingFromDate(LocalDate fromDate) {
		return (root, query, builder) -> fromDate == null ? builder.conjunction()
				: builder.greaterThanOrEqualTo(root.get("vehicleBookingDate"), fromDate);
	}

	public static Specification<VehicleBookingHdr> bookingTillDate(LocalDate toDate) {
		return (root, query, builder) -> toDate == null ? builder.conjunction()
				: builder.lessThanOrEqualTo(root.get("vehicleBookingDate"), toDate);
	}

	public static Specification<VehicleBookingHdr> unit(String unit) {
		return (root, query, builder) -> unit == null || unit.trim().isEmpty() ? builder.conjunction()
				: builder.equal(root.get("unit"), unit.trim());
	}

	public static Specification<VehicleBookingHdr> vehicleTypeMasterId(Long vehicleTypeMasterId) {
		return (root, query, builder) -> vehicleTypeMasterId == null ? builder.conjunction()
				: builder.equal(root.get("vehicleTypeMasterId"), vehicleTypeMasterId);
	}

	public static Specification<VehicleBookingHdr> vehicleNumber(String vehicleNumber) {
		return (root, query, builder) -> vehicleNumber == null || vehicleNumber.trim().isEmpty()
				? builder.conjunction()
				: builder.like(builder.lower(root.get("vehicleNumber")),
						"%" + vehicleNumber.trim().toLowerCase() + "%");
	}

	public static Specification<VehicleBookingHdr> vehicleBookingStatusId(Long vehicleBookingStatusId) {
		return (root, query, builder) -> vehicleBookingStatusId == null ? builder.conjunction()
				: builder.equal(root.get("vehicleBookingStatusId"), vehicleBookingStatusId);
	}

	public static Specification<VehicleBookingHdr> destination(String destination) {
		return (root, query, builder) -> destination == null || destination.trim().isEmpty()
				? builder.conjunction()
				: builder.like(builder.lower(root.get("destination")),
						"%" + destination.trim().toLowerCase() + "%");
	}
}