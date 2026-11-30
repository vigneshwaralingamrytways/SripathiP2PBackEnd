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
import javax.persistence.OneToOne;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
public class ExportInvoiceHdr extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private Long exportInvoiceHdrId;

	@Lob
	private String specialInstructions;

	private String invoiceNo;

	private LocalDate invoiceDate;

	private String proformaNo;

	private LocalDate proformaDate;

	private String iecNo;

	private String preCarriageBy;

	private String despatchedThrough;

	private String finalDestination;

	private String countryOfFinalDestination;

	private String country;

	private String flightNo;

	private String despatchDocNo;

	private String incoTerms;

	private String portOfLoading;

	private String loadingType;

	@Lob
	private String consignee;

	@Lob
	private String buyer;

	@Lob
	private String buyerBank;

//	private String portOfShipment;

	private String placeOfReceipt;

	private String portOfDischarge;

	private Long productCategoryId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "productCategoryId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private ProductGroupMaster productGroupMaster;

	private String billTo;

	private int companyId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "companyId", nullable = false, insertable = false, updatable = false)
	private InvoiceCompanyMaster company;

	private String companyLocation;

	private String unit;

	private String poNumber;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate purchaseDate;

	private Long customer;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "customer", nullable = true, insertable = false, updatable = false)
	private CustomerMaster customers;

	private String address1;

	private String gstNumber1;

	private Long dealerDirectCustomer;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "dealerDirectCustomer", nullable = true, insertable = false, updatable = false)
	private CustomerMaster dealers;

	private String address2;

	private String gstNumber2;

	private String deliveryAddress;

	private String paymentTerms;

	private String insurance;

	private String orderType;

	private Long proformaInvoiceHdrId; // For Export Order

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "proformaInvoiceHdrId", nullable = false, insertable = false, updatable = false)
	private ProformaInvoiceHdr proformaInvoiceHdr;

	private Long exportInvoiceStatusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "exportInvoiceStatusId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private ExportInvoiceStatusMaster statusMaster;

	@Lob
	private String remarks;

	private String notifyParty1;

	private String notifyParty2;

	@Lob
	private String notify1;

	@Lob
	private String notify2;

	@Fetch(FetchMode.SUBSELECT)
	@OneToMany(mappedBy = "exportInvoiceHdr", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
//	@JsonManagedReference
	private List<ExportInvoiceDetail> exportInvoiceDetails;

	private String paymentNote;

	private Integer createdBy;

	private String deliveryTerms;

	private String approvedByForEi;

	private LocalDate approvedDateForEi;

	private String cancelRemarksForEi;

	private String cancelledByForEi;

	private LocalDate cancelledDateForEi;

	private String transportBy;

	private String policyNo;

	private String deliveryAddress1;

	private String reviewedBy;

	private LocalDate reviewedDate;

	private String createBy;

	private String gstNo;

	private String userType;

	private BigDecimal oceanFreight;

	private BigDecimal commision;

	private BigDecimal discount;

	private BigDecimal fob;

	private String showOceanFreight;
	private String showInsurance;
	private String showCommision;
	private String showDiscount;
	private String showFob;

	@Column(precision = 18, scale = 3)
	private BigDecimal totalAmount;

	private boolean cfaStockApproval = false;

	private String cfaStockStatus;

	private String cfaStockApprovedBy;

	private LocalDate cfaStockApprovedDate;

	private String cfaStockApprovalRemarks;

	private String cfaStockCancelledBy;

	private LocalDate cfaStockCancelledDate;

	private String cfaStockCancelledRemarks;

	private String cfaStockReason;

	@Transient
	private List<Long> deliveryNoteHdrIds;

	@Transient
	private LocalDate fromDate;

	@Transient
	private LocalDate toDate;

	@Transient
	private String invoiceType;
}
