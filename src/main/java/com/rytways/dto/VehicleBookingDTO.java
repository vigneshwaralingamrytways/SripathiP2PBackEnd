package com.rytways.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VehicleBookingDTO {
	private Long vehicleBookingHdrId;

	private LocalDate dispatchDate;
	private String dispatchNo;
	private String customerName;
	private String vehicleBookingNo;
	private LocalDate vehicleBookingDate;

	private String transportName;
	private String pickUpAddress;
	private String deliveryAddress;
	private String vehicleType;
	private String vehicleNumber;

	private BigDecimal capacity;

	private String driverContact;

	private BigDecimal charges;

	private String statusName;
	private String isDispatchOrdered;
	private String vehicleBookingStatus;
}
