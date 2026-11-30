package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class CoDetail extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private Long rowId;

	private Long proformaInvoiceDetailId; // For Export Order

	@NotBlank(message = "Product quality is required")
	private String productQuality;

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
	private BigDecimal balanceQty;

	@Column(precision = 10, scale = 3)
	private BigDecimal balanceQtyForDn;

	private Double billingRate;

	private String hsnCode;

	private String tax;

	private Double productPrice;

	private String modifyRemarks;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate crDate;

	@Lob
	private String specialInstructions;

	private String colorShade;

	private String productCode;

	private Integer noOfSheets;

	@Column(precision = 10, scale = 2)
	private BigDecimal reamWeight;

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
	@JoinColumn(name = "coHdrId", referencedColumnName = "rowId", nullable = false)
	@JsonIgnoreProperties("coDetails")
	private CoHdr coHdr;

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

	private String status = "Open";

	private String conversionPoint;

	@Column(precision = 10, scale = 3)
	private BigDecimal invoicedQty;

	@Column(precision = 10, scale = 3)
	private BigDecimal invoicedQtyForDn;

	private BigDecimal incentiveAmount = BigDecimal.ZERO;

	private String uom;
	private String isDispatched="No";

	private Long subProductId;

//	@Transient
	private String cancelRemarks;

	@Transient
	private boolean isCancelled = false;

	@Column(precision = 10, scale = 2)
	private BigDecimal baseGsr;

	@Transient
	@Column(precision = 10, scale = 3)
	private BigDecimal quantity1;

	@Transient
	private Long uniqueId;

	@Transient
	private Double reelDiscount;

	@Transient
	private Double cashDiscount;

	@Transient
	private String orderType;

	@Transient
	private LocalDate fromDate;

	@Transient
	private LocalDate toDate;

	private BigDecimal topUpAmount;
	private String isNoteBookOrder;// Yes or No

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		CoDetail orderItem = (CoDetail) o;
		return Objects.equals(gsm, orderItem.gsm) && Objects.equals(productQuality, orderItem.productQuality)
				&& Objects.equals(colorShade, orderItem.colorShade);
	}

	@Override
	public int hashCode() {
		return Objects.hash(gsm, productQuality, colorShade);
	}

	@Transient
	private LocalDate poFromDate;

	@Transient
	private LocalDate poToDate;

	@Transient
	private LocalDate ccFromDate;

	@Transient
	private LocalDate ccToDate;
	@Transient
	private String orderNo;
	@Transient
	private String isBalNeed;

	private String purposeOfUse;
	@Transient
	private String soNo;
}
