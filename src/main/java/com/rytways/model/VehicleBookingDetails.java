package com.rytways.model;

import java.time.LocalDate;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class VehicleBookingDetails extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long vehicleBookingDetailsId;

	private Long vehicleBookingHdrId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "vehicleBookingHdrId", nullable = false, insertable = false, updatable = false)
	@JsonIgnoreProperties("vehicleBookingDetails")
	private VehicleBookingHdr vehicleBookingHdr;

	private Long dispatchOrderHdrId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "dispatchOrderHdrId", nullable = false, insertable = false, updatable = false)
	private DispatchOrderHdr dispatchOrderHdr;

	private LocalDate dispatchDate;

	private String dispatchNo;
}