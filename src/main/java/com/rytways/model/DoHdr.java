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
import javax.persistence.OneToOne;
import javax.persistence.Transient;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
public class DoHdr extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private Long doHdrId;
	private Long dispatchOrderHdrId;
	private Long rowId;//coHdrPk id

	private LocalDate dispatchDate;

	private String dispatchNo;
	private String invoiceNo;
	@Lob
	private String deliveryAddress;
	@Lob
	private String pickupLocation;

	private String capacity;
	private String unit;

	private Long vehicleTypeId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "vehicleTypeId", nullable = false, insertable = false, updatable = false)
	private VehicleTypeMaster vehicleTypeMaster;
	
	
	private Long customerMasterId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "customerMasterId", nullable = false, insertable = false, updatable = false)
	private CustomerMaster customerMaster;

//	@OneToMany(mappedBy = "dispatchOrderHdr", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
//	private List<DispatchOrderDetails> dispatchOrderDetails;

	private Long dispatchStatusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "dispatchStatusId", nullable = false, insertable = false, updatable = false)
	private DispatchStatusMaster dispatchStatus;
	private Long companyId;
	private String companyLocation;
	private Long productCategoryId;
	private String paymentTerms;
	
	@Transient
	private LocalDate fromDate;

	@Transient
	private LocalDate toDate;
	@Transient
	private List<DoDetail> doDetail;
}
