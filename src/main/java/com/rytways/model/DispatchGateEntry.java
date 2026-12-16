package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Transient;

import com.rytways.Convertor.DurationToSecondsConverter;

import java.time.Duration;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DispatchGateEntry {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long dispatchGateEntryId;

	private Long vehicleBookingHdrId;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "vehicleBookingHdrId", nullable = false, insertable = false, updatable = false)
	private VehicleBookingHdr vehicleBookingHdr;

	private LocalDateTime inTime;
	private LocalDateTime outTime;
	private Long approvedBy;
	private LocalDateTime approvedOn;
	
	
	// outTime-InTime
	@Convert(converter = DurationToSecondsConverter.class)
	private Duration dispatchedTime;

	private String gateEntryStatus;
	private String drivingLicense;
	private String vehicleFitnessCertificate;
	private String insurance;
	private String pollutionCertificate;

	private LocalDate vehicleFitnessExpiryDate;
	private LocalDate insuranceExpiryDate;
	private LocalDate pollutionExpiryDate;
	private LocalDate weighmentDate;
	private String weighmentNo;
	private BigDecimal emptyWeight;// (kg)
	private BigDecimal fullLoadWeight;
	private String isGatePass="No";//if gate pas  yes then then only alowew the out time
	@Transient
	private String typeOfTime;
	@Transient
	private String vehicleBookingNo;
	@Transient
	private String vehicleNumber;
	@Transient
	private LocalDate gateEntryDate;
	@Transient
	private LocalDate gateOutDate;

}
