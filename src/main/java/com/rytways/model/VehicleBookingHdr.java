package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Transient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class VehicleBookingHdr extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long vehicleBookingHdrId;

	private String vehicleBookingNo;

	private LocalDate vehicleBookingDate;
	private String unit;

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
	@Lob
	private String remarks;

	private Long vehicleBookingStatusId;
	private String isDispatchOrdered = "No";
	private String isInvoiced = "No";
	private String isLoaded = "No";// scanned
	private String destination;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "vehicleBookingStatusId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private VehicleBookingStatusMaster vehicleBookingStatus;

	@OneToMany(mappedBy = "vehicleBookingHdr", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
//	@JsonIgnoreProperties("vehicleBookingHdr")
	@JsonIgnoreProperties({ "vehicleBookingHdr", "hibernateLazyInitializer", "handler" })
	private List<VehicleBookingDetails> vehicleBookingDetails;
	@Transient
	private DispatchGateEntry dispatchGateEntry;
	@Transient
	private LocalDate fromDate;
	@Transient
	private LocalDate toDate;
	@Transient
	private String activityTitle;

}