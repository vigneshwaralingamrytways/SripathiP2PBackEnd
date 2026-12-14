package com.rytways.model;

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

@Entity
@Setter
@Getter
public class DispatchOrderHdr {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long dispatchOrderHdrId;

	private Long rowId;// coHdr pk id
	private LocalDate dispatchDate;

	private String dispatchNo;
	private String invoiceNo;
	@Lob
	private String deliveryAddress;
	@Lob
	private String pickupLocation;

	private String capacity;

	private Long vehicleTypeId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "vehicleTypeId", nullable = false, insertable = false, updatable = false)
	private VehicleTypeMaster vehicleTypeMaster;
//	private String customerMasterIds;
	private Long customerMasterId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "customerMasterId", nullable = false, insertable = false, updatable = false)
	private CustomerMaster customerMaster;

	@OneToMany(mappedBy = "dispatchOrderHdr", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
	@JsonIgnoreProperties("dispatchOrderHdr")
	private List<DispatchOrderDetails> dispatchOrderDetails;

	private Long dispatchStatusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "dispatchStatusId", nullable = false, insertable = false, updatable = false)
	private DispatchStatusMaster dispatchStatus;
	
	private Long productCategoryId;
	@Lob
	private String remarks;
	private String unit;
	private String isDetailSaved = "No";
	private String isVehicleBooked = "No";
	private String isInvoiced = "No";
	private String isLoaded = "No";//scan
	private String destination;
	@Transient
	private LocalDate fromDate;

	@Transient
	private LocalDate toDate;
	@Transient
	private List<Long> ids;
}
