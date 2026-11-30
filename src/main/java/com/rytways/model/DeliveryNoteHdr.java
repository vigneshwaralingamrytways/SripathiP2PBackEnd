package com.rytways.model;

import java.time.LocalDate;
import java.util.List;

import javax.persistence.CascadeType;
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
public class DeliveryNoteHdr extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private Long deliveryNoteHdrId;

	private String deliveryNoteNo;

	private LocalDate deliveryDate;

	@Lob
	private String consignee;

	private int companyId;
//
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "companyId", nullable = false, insertable = false, updatable = false)
	private InvoiceCompanyMaster companyMaster;
//
	private String companyLocation;

	private String despatchedThrough;

	private String destination;

	private String country;

	private String flightNo;

	private String toleranceType;

	private String tolerance;

	private String despatchDocNo;

	private String termsOfDelivery;

	private String portOfLoading;

	private String portOfShipment;

	private Long rowId; // CoHdr Id

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "rowId", nullable = false, insertable = false, updatable = false)
	private CoHdr coHdr;

	private Long proformaInvoiceHdrId; // For Export Order

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "proformaInvoiceHdrId", nullable = false, insertable = false, updatable = false)
	private ProformaInvoiceHdr proformaInvoiceHdr;

	private Long productCategoryId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "productCategoryId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private ProductGroupMaster productGroupMaster;

//	private Long exportInvoiceHdrId; // For Export Order
//
//	@ManyToOne(fetch = FetchType.EAGER)
//	@JoinColumn(name = "exportInvoiceHdrId", nullable = true, insertable = false, updatable = false)
//	private ExportInvoiceHdr exportInvoiceHdr;

	private String billTo;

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

	private String supplierReference;

	private String placeOfReceipt;

	private String otherReference;

	private String orderType;

	private Long exportInvoiceStatusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "exportInvoiceStatusId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private ExportInvoiceStatusMaster statusMaster;

	@Lob
	private String remarks;

	@Fetch(FetchMode.SUBSELECT)
	@OneToMany(mappedBy = "deliveryNoteHdr", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
	private List<DeliveryNoteDetail> deliveryNoteDetails;

	private String paymentNote;

	private String modeOfPackaging;

//	private Integer createdBy;

	private String deliveryTerms;

	private String approvedByForDn;

	private LocalDate approvedDateForDn;

	private String portOfDischarge;

	private String cancelRemarksForDn;

	private String cancelledByForDn;

	private LocalDate cancelledDateForDn;

	private String transportBy;

	private String policyNo;

	private String deliveryAddress1;

	private String ewayBillNo;

	private LocalDate ewayBillDate;

	private String reviewedBy;

	private LocalDate reviewedDate;

	private String createBy;

	private String gstNo;

	private String userType;

	private String exportOrderStatus = "Open";

	@Transient
	private LocalDate fromDate;

	@Transient
	private LocalDate toDate;
}
