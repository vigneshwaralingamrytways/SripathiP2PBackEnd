package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity

public class VehicleBooking extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long vehicleBookingId;

	private LocalDate dispatchDate;
	private String dispatchNo; 
	private Long dispatchOrderHdrId;
	
	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "dispatchOrderHdrId", nullable = false, insertable = false, updatable = false)
	private DispatchOrderHdr dispatchOrderHdr;
	
	private String vehicleBookingNo;
	private LocalDate vehicleBookingDate;

	private String transportName;
	private String pickUpAddress;
	private String deliveryAddress;
	 
	private Long vehicleTypeMasterId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "vehicleTypeMasterId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private VehicleTypeMaster vehicleTypeMaster;

	private String vehicleNumber;

	private BigDecimal capacity;

	private String driverContact;

	private BigDecimal charges;

	private Long vehicleBookingStatusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "vehicleBookingStatusId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private VehicleBookingStatusMaster vehicleBookingStatus;
}