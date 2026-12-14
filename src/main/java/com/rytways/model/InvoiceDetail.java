package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class InvoiceDetail extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long invoiceItemId;

	private String orderId;

	private String poNumber;

	private Long rowId; // Co Detail Id
	private Long doHdrId;
	private Long dodetailsId;
	
	private LocalDate ccDate;

	private LocalDate orderDate;

	@ManyToOne
	@JoinColumn(name = "invoiceId", nullable = false)
	@JsonIgnoreProperties("invoiceDetails")
	private InvoiceHdr invoiceHdr;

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

	private Double gst = Double.valueOf(12);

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
	/// newly added
	@Column(precision = 10, scale = 1)
	private BigDecimal noOfReelsPerBundle;

	@Column(precision = 10, scale = 1)
	private BigDecimal noOfReamsPerBundle;

	@Column(precision = 10, scale = 1)
	private BigDecimal noOfSheetsPerReam;
	///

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
	private Long dispatchOrderDetailsId;

	@Column(precision = 18, scale = 2)
	private BigDecimal cashDiscount;

	@Column(precision = 18, scale = 2)
	private BigDecimal creditNote;

	@Column(precision = 18, scale = 2)
	private BigDecimal nsr;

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
