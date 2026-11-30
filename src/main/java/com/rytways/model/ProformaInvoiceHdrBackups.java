package com.rytways.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ProformaInvoiceHdrBackups extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long proformaInvoiceHdrBackupsId;
	private Long proformaInvoiceHdrId;

//	@ManyToOne(fetch = FetchType.EAGER)
//	@JoinColumn(name = "proformaInvoiceHdrId", nullable = false, insertable = false, updatable = false)
//	private ProformaInvoiceHdr proformaInvoiceHdr;
	private String rfqType;

	@Lob
	private String consignee;

	private String proformaNo; // Auto Gen

	private String invoiceNo; // Auto Gen

	private LocalDate proformaDate;

	private Long productCategoryId;

	@Lob
	private String lcTerms; // Only if Payment Terms is LC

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

//	private String bandDetails;

	private Long bankDetailId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "bankDetailId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private BankDetailMaster bankDetailMaster;

	private String hsnCode;

	private String poNumber;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate purchaseDate;

	private Long customer;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "customer", nullable = true, insertable = false, updatable = false)
	private CustomerMaster customers;

	private Long dealerDirectCustomer;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "dealerDirectCustomer", nullable = true, insertable = false, updatable = false)
	private CustomerMaster dealers;

	private String deliveryAddress;

	private String paymentTerms;

	private String country;

	private String incoTerms;

	private String modeOfTransport;

//	private String shipment;

	private LocalDate shipmentDate;

	private String toleranceType;

	private String tolerance;

	private String packing;

	private String piValidity;

//	private String portOfDespatch;

	private String portOfLoading;

	private String modeOfPackaging;

	private String currency;

	private String portOfDischarge;

	private Long exportInvoiceStatusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "exportInvoiceStatusId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private ExportInvoiceStatusMaster statusMaster;

	@Lob
	private String remarks;

	private Long rfqHdrId;

//	@ManyToOne(fetch = FetchType.EAGER)
//	@JoinColumn(name = "rfqHdrId", nullable = false, insertable = false, updatable = false)
//	private RfqHdr rfqHdr;

	private String approvedByForPi;

	private LocalDate approvedDateForPi;

//	private String portOfDestination;

	private String finalDestination;

	private String countryOfFinalDestination;

	private String orderType;

	private String cancelRemarksForPi;

	private String cancelledByForPi;

	private LocalDate cancelledDateForPi;

	private String deliveryAddress1;

	private String orderStatus = "Open";

	private String exportInvoiceCreated = "No";

	private String cfsGenerated = "No";

	@Lob
	private String specialInstructions;

	@Transient
	private LocalDate fromDate;

	@Transient
	private LocalDate toDate;

//	@Fetch(FetchMode.SUBSELECT)
//	@OneToMany(mappedBy = "proformaInvoiceHdr", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
	@Transient
	private List<ProformaInvoiceDetail> proformaInvoiceDetails;
	@Transient
	private List<ProformaInvoiceDetailBackups> proformaInvoiceDetailsBackups;

	private Long version;
	private LocalDateTime backedUpOn;
}
