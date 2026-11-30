package com.rytways.mssql4.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "sales_invoices")
@Getter
@Setter
public class TallySalesInvoiceEntity {

	@Id
	private Long id;

	private Integer unitId;
	private String tallySyncStatus;
	private LocalDateTime tallySyncAt;

	@Column(columnDefinition = "TEXT")
	private String tallySyncExceptionMessage;

	private String invoiceNo;
	private LocalDate invoiceDate;
	private String voucherType;
	private String salesLedger;
	private String customerName;

	@Column(columnDefinition = "TEXT")
	private String customerAddress;

	private String customerGst;
	private String consigneeName;

	@Column(columnDefinition = "TEXT")
	private String consigneeAddress;

	private String consigneeGst;
	private String deliveryNoteNo;
	private LocalDate deliveryNoteDate;
	private String despatchedThrough;
	private String otherReference;
	private String termsOfPayment;
	private String termsOfDelivery;
	 
	private Integer fscApplicable;

	private String freightLedger;
	@Column(precision = 18, scale = 2)
	private BigDecimal freightValue;

	private String insuranceLedger;
	@Column(precision = 18, scale = 2)
	private BigDecimal insuranceValue;

	private String tcsLedger;
	@Column(precision = 18, scale = 2)
	private BigDecimal tcsValue;

	private String cgstLedger;
	@Column(precision = 18, scale = 2)
	private BigDecimal cgstValue;

	private String sgstLedger;
	@Column(precision = 18, scale = 2)
	private BigDecimal sgstValue;

	private String igstLedger;
	@Column(precision = 18, scale = 2)
	private BigDecimal igstValue;

	@Column(precision = 18, scale = 2)
	private BigDecimal roundingOff;

	@Column(precision = 18, scale = 2)
	private BigDecimal netAmount;

	private LocalDateTime createdAt;
}