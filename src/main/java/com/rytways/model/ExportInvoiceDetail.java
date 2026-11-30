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
public class ExportInvoiceDetail extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private Long exportInvoiceDetailId;

	@NotBlank(message = "Product quality is required")
	private String productQuality;
	
	private Long deliveryNoteDetailId;

	private String deliveryNoteNo;

	private String containerNo;

	private String sealNo;
	
	private String shippingMarks;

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

	@Column(name = "unit", length = 15)
	private String unit;

	@NotNull(message = "Quantity is required")
	@Column(precision = 10, scale = 3)
	private BigDecimal quantity;

	@Column(precision = 10, scale = 3)
	private BigDecimal availableQty;

	@Column(precision = 10, scale = 3)
	private BigDecimal packingQty;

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

	private String modeOfPackaging;
	
	private String noOfBundles;

//	@Column(precision = 10, scale = 2)
	private String noOfReams;

//	@Column(precision = 10, scale = 2)
	private String noOfPallet;

//	@Column(precision = 10, scale = 2)
	private String palletWeight;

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
	@JoinColumn(name = "exportInvoiceHdrId", nullable = false)
	@JsonIgnoreProperties("exportInvoiceDetails")
	private ExportInvoiceHdr exportInvoiceHdr;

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

	@Lob
	private String nomenclature;

	private BigDecimal baseGsr;

	private String status;

	private String conversionPoint;

	@Column(precision = 10, scale = 3)
	private BigDecimal invoicedQty;

	private BigDecimal incentiveAmount = BigDecimal.ZERO;

	private String uom;

	private Long subProductId;
	
	@Column(precision = 10, scale = 2)
	private BigDecimal additionalReams;
	
	@OneToMany(mappedBy = "exportInvoiceDetail", cascade = CascadeType.ALL, fetch = FetchType.EAGER,orphanRemoval = true)
	@JsonManagedReference
	private List<ContainerDetails> containerDetails;

	@Transient
	private String description;

	@Transient
	private Double rate;

	private Double totalAmt;

	
}
