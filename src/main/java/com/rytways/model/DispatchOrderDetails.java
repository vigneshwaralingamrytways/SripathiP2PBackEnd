package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;

import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DispatchOrderDetails {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long dispatchOrderDetailsId;
	private Long coDetailsId;
	private Long coHdrId;
	private Long customerId;

	private Long dispatchOrderHdrId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "dispatchOrderHdrId", nullable = false, insertable = false, updatable = false)
//	@JsonIgnoreProperties("dispatchOrderDetails")
	@JsonIgnore
	private DispatchOrderHdr dispatchOrderHdr;

	private Long dispatchOrderLoadPositionId;
	@OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
	@NotFound(action = NotFoundAction.IGNORE)
	@JoinColumn(name = "dispatchOrderLoadPositionId", nullable = true, insertable = false, updatable = false)
//	@JsonIgnoreProperties("dispatchOrderDetails")
	private DispatchOrderLoadPosition dispatchOrderLoadPosition;

	private String orderId;

	private String poNumber;

	private LocalDate ccDate;

	private LocalDate orderDate;

	private String productQuality;

//	@NotNull(message = "GSM is required")
	@Column(precision = 10, scale = 1)
	private BigDecimal gsm;

	@Column(precision = 10, scale = 2)
	private BigDecimal sizeA;

	@Column(precision = 10, scale = 2)
	private BigDecimal sizeB;

	@Column(precision = 10, scale = 4)
	private BigDecimal sizeA1;

	@Column(precision = 10, scale = 4)
	private BigDecimal sizeB1;

	private String modeOfPacking;

	@Column(name = "unit", length = 15)
	private String unit;

	@NotNull(message = "Quantity is required")
	@Column(precision = 10, scale = 3)
	private BigDecimal quantity;

	private String pckType;

	private Double stdPrice;

	private Double newPrice;

	private Double dealerDiscount;

	private Double addDiscount;

	private Double gst;

	private Long productId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "productId", referencedColumnName = "id", insertable = false, nullable = false, updatable = false)
	private ProductCatalog product;

	private Double netAmt;

	private Double totalAmt;

	private BigDecimal additionalNoOfReams;

	private Double cgst;

	private Double sgst;

	private Double igst;

	@Column(precision = 10, scale = 1)
	private BigDecimal noOfreels;

	@Column(precision = 10, scale = 2)
	private BigDecimal reelWeight;

	@Column(precision = 10, scale = 2)
	private BigDecimal reamWeight;

	@Column(precision = 10, scale = 1)
	private BigDecimal noOfReams;

	@Column(precision = 10, scale = 1)
	private BigDecimal noOfBundles;

	@Column(precision = 10, scale = 3)
	private BigDecimal invoicedQty;

	@Column(precision = 10, scale = 3)
	private BigDecimal balanceQty;

	@Column(precision = 10, scale = 2)
	private BigDecimal bundleWeight;

	@Column(precision = 10, scale = 2)
	private BigDecimal loadedWeight;

	private String salesLedger;

	private String stockItem;

	private String godown;

	private String batchName;

	private Double rate;

	private BigDecimal tcs;

	private String ro;

	private String ledgerName;

	private Double ledgerAmount;

	private String narration;

	private String lotNo;

	private String complaintRaised = "No";

	@Column(precision = 18, scale = 2)
	private BigDecimal cashDiscount;

	@Column(precision = 18, scale = 2)
	private BigDecimal creditNote;

	@Column(precision = 18, scale = 2)
	private BigDecimal nsr;
	
	private String isLoaded="No";

//	@Transient
	private String uom;

//	@Transient
	private String hsncode;

	@Transient
	private String description;

	@Transient
	private String size;

	@Transient
	private String ratePerUom;

	@Transient
	private String per;

	@Transient
	private Double discountPercentage;

	@Transient
	private Double totalAmt1;

	@Transient
	private LocalDate fromDate;

	@Transient
	private LocalDate toDate;

	@Transient
	private Integer serialNo;

}