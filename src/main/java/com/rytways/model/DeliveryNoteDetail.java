package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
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
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
public class DeliveryNoteDetail extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private Long deliveryNoteDetailId;

	private Long exportInvoiceDetailId;

	private Long proformaInvoiceDetailId;

	private Long rowId; // Co Detail Id

	@NotBlank(message = "Product quality is required")
	private String productQuality;

	private BigDecimal baseGsr;

	@NotNull(message = "GSM is required")
	@Column(precision = 10, scale = 1)
	private BigDecimal gsm;

	@Column(precision = 10, scale = 2)
	private BigDecimal sizeA;

	@Column(precision = 10, scale = 2)
	private BigDecimal exportPrice;

	@Column(precision = 10, scale = 2)
	private BigDecimal sizeB;

	@Column(precision = 10, scale = 4)
	private BigDecimal sizeA1;

	@Column(precision = 10, scale = 4)
	private BigDecimal sizeB1;

	private String grain;

	private String modeOfPacking;

	private String modeOfPackaging;

	@Column(name = "unit", length = 15) 
	private String unit;

	@NotNull(message = "Quantity is required")
	@Column(precision = 10, scale = 3)
	private BigDecimal quantity;

	private BigDecimal dispatchedQty;

	private Double billingRate;

	private String hsnCode;

	private String tax;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate crDate;

	@Lob
	private String specialInstructions;

	private String colorShade;

	private String productCode;

	private Integer noOfSheets;

	@Column(precision = 10, scale = 2)
	private BigDecimal reamWeight;
	
//	@Column(precision = 10, scale = 2)
//	private BigDecimal noOfReams;
//	
//	@Column(precision = 10, scale = 2)
//	private BigDecimal noOfBundles;
//	
//	@Column(precision = 10, scale = 2)
//	private BigDecimal noOfPallet;
	
//	@Column(precision = 10, scale = 2)
//	private BigDecimal palletWeight;
	
//	@Column(precision = 10, scale = 2)
	private String noOfReams;
	
//	@Column(precision = 10, scale = 2)
	private String noOfBundles;
	
//	@Column(precision = 10, scale = 2)
	private String noOfPallet;
	
	private String palletWeight;
	
	@Column(precision = 10, scale = 2)
	private BigDecimal additionalReams;
	
	
	
	@Column(precision = 10, scale = 2)
	private BigDecimal noOfReel; 

	@Column(precision = 10, scale = 2)
	private BigDecimal coreID;

	@Column(precision = 10, scale = 2)
	private BigDecimal reamOD;

	private String comments;

	private String pckType;

	private int lineItemNo;

	@Column(name = "item_code", length = 25)
	private String itemCode;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate ccDate;

	@ManyToOne
	@JoinColumn(name = "deliveryNoteHdrId", nullable = false)
	@JsonIgnoreProperties("deliveryNoteDetails")
	private DeliveryNoteHdr deliveryNoteHdr;

	private BigDecimal balanceQty;

	private Double stdPrice;

	private Double freightRebate;

	private Double reelRebate;

	private Double dealerDiscount;

	private Double addDiscount;

	private Double orderPrice;

	private Double gst = Double.valueOf(12);

	private Long productId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "productId", referencedColumnName = "id", insertable = false, nullable = false, updatable = false)
	private ProductCatalog product;

	private Double netAmt;

	private String specStatus = "Pending";

	private String nomenclature;

	private String status;

	private String conversionPoint;

	@Column(precision = 10, scale = 3)
	private BigDecimal invoicedQty;

	private BigDecimal incentiveAmount = BigDecimal.ZERO;

	private String uom;

	private Long subProductId;

	@Transient
	private String description;

	@Transient
	private Double rate;

	@Transient
	private String per;

	@Transient
	private Double totalAmt;

	@Transient
	private Double discountPercentage;

	@OneToMany(mappedBy = "deliveryNoteDetail", cascade = CascadeType.ALL, fetch = FetchType.EAGER,orphanRemoval = true)
	@JsonManagedReference
	private List<PackingListData> packingListData;

//	@Transient
//	private List<PackingListData> packingListData;
}
