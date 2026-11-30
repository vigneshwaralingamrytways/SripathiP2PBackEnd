package com.rytways.model;

import java.math.BigDecimal;
import java.util.Map;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class RfqDetailBackups extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private Long rfqDetBackupId;
	private Long rfqDetId;

//	@ManyToOne(fetch = FetchType.EAGER)
//	@JoinColumn(name = "rfqDetId", referencedColumnName = "rfqDetId", insertable = false, nullable = false, updatable = false)
//	private RfqDetail rfqDet;

	@NotBlank(message = "Product quality is required")
	private String productQuality;

	@NotNull(message = "GSM is required")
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

	private String grain;

	private String modeOfPacking;

	@Column(name = "unit", length = 15)
	private String unit;

	@NotNull(message = "Quantity is required")
	@Column(precision = 10, scale = 3)
	private BigDecimal quantity;

//	@NotNull(message = "Quantity is required")
	@Column(precision = 10, scale = 3)
	private BigDecimal balanceQty;

//	private Double billingRate;
//
//	private Double billingTotal;
//
//	private Double exchangeRate;

	private Integer noOfSheets;

	@Column(precision = 10, scale = 2)
	private BigDecimal reamWeight;

	@Column(precision = 10, scale = 2)
	private BigDecimal coreID;

	@Column(precision = 10, scale = 2)
	private BigDecimal reamOD;

	private String pckType;

	
	private Long rfqHdrBackupId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "rfqHdrBackupId", insertable = false, nullable = false, updatable = false)
	@JsonIgnore
	private RfqHdrBackups rfqHdrBackup;
	
	
	private Long rfqHdrId;
//
//	@ManyToOne(fetch = FetchType.LAZY)
//	@JoinColumn(name = "rfqHdrId", insertable = false, nullable = false, updatable = false)
//	@JsonIgnore
//	private RfqHdr rfqHdr;

	private Double stdPrice;

	private Long productId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "productId", referencedColumnName = "id", insertable = false, nullable = false, updatable = false)
	private ProductCatalog product;

	private Double netAmt;

	private String specStatus = "Pending";

//	private String nomenclature;

	private String status;

	@Column(precision = 10, scale = 3)
	private BigDecimal invoicedQty;

	private BigDecimal incentiveAmount = BigDecimal.ZERO;

	private String uom;

	private Long subProductId;

	private BigDecimal baseGsr;

//	private BigDecimal ddbPercentage;
//	
//	private BigDecimal rodtepPercentage;
//	
//	private BigDecimal chaCharges;
//	
//	private BigDecimal localCharges;
//	
//	private BigDecimal oceanFreight;
//	
//	private BigDecimal thcCharges;
//	
//	private BigDecimal commission;
//	
//	private BigDecimal pallet;
//	
//	private BigDecimal insurance;
//	
	private BigDecimal exportPrice;
//	
//	private BigDecimal priceDifference;
//	
//	private BigDecimal otherCharges;
//
//	private BigDecimal bankCharges;
//
//	private BigDecimal cashDiscount;
//
//	private BigDecimal dealerDiscount;
//
//	private BigDecimal reelDiscount;

	@Transient
	private Map<String, String> dynamicFields;
	private Long version;
}
