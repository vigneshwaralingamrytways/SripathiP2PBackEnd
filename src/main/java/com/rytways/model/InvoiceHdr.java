package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Index;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Transient;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter

public class InvoiceHdr extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long invoiceId;

	private String invoiceNo;

	private String productType;

	@Lob
	private String dispatchDeliveryAddress;

	private LocalDate invoiceDate = LocalDate.now();

	private LocalDate effectiveInvoiceDate = LocalDate.now();

	private int companyId;

	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = InvoiceCompanyMaster.class)
	@JoinColumn(name = "companyId", nullable = false, insertable = false, updatable = false)
	private InvoiceCompanyMaster company;

	@Lob
	private String companyLocation;

	private Long productCategoryId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "productCategoryId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private ProductGroupMaster productGroupMaster;

	private Long voucherId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "voucherId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private VoucherTypeMaster voucherMaster;

	private Long voucherTypeId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "voucherTypeId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private ManageUnitLedger voucherTypeMaster;

	private String unit;

	private Long dealerDirectCustomer;

	@OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "dealerDirectCustomer", nullable = true, insertable = false, updatable = false)
	private CustomerMaster dealers;

	private Long customer;

	@OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "customer", nullable = true, insertable = false, updatable = false)
	private CustomerMaster customers;

	@Column(precision = 18, scale = 2)
	private BigDecimal cashDiscount;

	private Double cashDiscountPercentage;

	@Column(precision = 18, scale = 2)
	private BigDecimal cashDiscountForCreditNote;

	private Double cashDiscountPercentageForCreditNote;

	private Integer cashDiscountDays;

	@Column(precision = 18, scale = 2)
	private BigDecimal paidAmount;

	private LocalDate paidDate;

	private String billTo;

	private BigDecimal tcs;

	private BigDecimal tcsPercentage;

	private String paymentTerms;

	private String insuranceNo;

	private String invoiceType;
	private Long doHdrId;

	@Lob
	private String deliveryAddress;

	@Lob
	private String deliveryAddress1;

	@Lob
	private String selectedBillToAddr;

	@Lob
	private String billToAddr;

	@Column(precision = 10, scale = 2)
	private BigDecimal freightAmount;

	@Column(precision = 10, scale = 2)
	private BigDecimal insuranceAmount;

	@Column(precision = 18, scale = 2)
	private BigDecimal cgst;

	@Column(precision = 18, scale = 2)
	private BigDecimal sgst;

	@Column(precision = 18, scale = 2)
	private BigDecimal igst;

	@Column(precision = 18, scale = 2)
	private BigDecimal netAmt;

	@Column(precision = 18, scale = 2)
	private BigDecimal totalAmt;

	private String vehicleNo;

	private String insurance;

	private String fscCertificateNo;

	private Long statusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "statusId", nullable = false, insertable = false, updatable = false)
	private InvoiceStatusMaster invoiceStatusMaster;

	private String reasonForApproval;

	private String approvalRemarks;

	private String approvedBy;

	private LocalDate approvedDate;

	private String cancelRemarks;

	private String cancelledBy;

	private LocalDate cancelledDate;

	private String acknowledgedBy;

	private LocalDateTime acknowledgedDate;

	private boolean isApprovalRequired = false;

	private Long cloneInvoiceId;

	@OneToMany(mappedBy = "invoiceHdr", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
	private List<InvoiceDetail> invoiceDetails;

	private String reference;

	private Double voucherNo;

//	private String voucherType;

	private String deliveryNoteNo;

	private LocalDate deliveryNoteDate;

	private String dispatchNo;

	private String dispatchThrough;

	private String destination;

	private String otherReference;

	private String termsOfDelivery;

	private String salesLedger;

	private String tallyName;

	private String consigneeGstNo;

	private String consigneeName;
	private String isNoteBook;
//	@Transient
	private Long dispatchOrderHdrId;

	@Transient
	private List<InvoiceDiscount> invoiceDiscount;

	@Transient
	private LocalDate fromDate;

	@Transient
	private LocalDate toDate;
	@Transient
	private Boolean isExportInvoice;

}
