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

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class RfqHdrBackups extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private Long rfqHdrBackupId;
	private Long rfqHdrId;

//	@OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
//	@JoinColumn(name = "rfqHdrId", nullable = true, insertable = false, updatable = false)
//	private RfqHdr rfqHdr;

	private String rfqType;

	private String rfqNo; // Auto Gen

	private LocalDate rfqDate;

	private Long productCategoryId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "productCategoryId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private ProductGroupMaster productGroupMaster;

	private String billTo = "Self";

	private int companyId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "companyId", nullable = false, insertable = false, updatable = false)
	private InvoiceCompanyMaster company;

	private String companyLocation;

	private String unit;

//	private String poNumber;
//
//	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
//	private LocalDate purchaseDate;

	private Long customer;

	@OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "customer", nullable = true, insertable = false, updatable = false)
	private CustomerMaster customers;

	private Long dealerDirectCustomer;

	@OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "dealerDirectCustomer", nullable = true, insertable = false, updatable = false)
	private CustomerMaster dealers;

//	private String deliveryAddress;

	private String paymentTerms;

	private String country = "India";

	private String incoTerms;

	private String modeOfTransport;

//	private String portOfDespatch;

	private String portOfLoading;

	private String portOfDischarge;

	private String finalDestination;

	private String modeOfPackaging;

	private String currency;

//	private String priceTerms;

	private Long exportInvoiceStatusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "exportInvoiceStatusId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private ExportInvoiceStatusMaster statusMaster;

	private String proformaStatus = "Open";

	private String proformaCreated = "No";

	@Lob
	private String remarks;

//	@Fetch(FetchMode.SUBSELECT)
//	@OneToMany(mappedBy = "rfqHdr", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
//	private List<RfqDetail> rfqDetails;

	private String approvedByForRfq;

	private LocalDate approvedDateForRfq;

//	private String portOfDestination;

	private String cancelRemarksForRfq;

	private String cancelledByForRfq;

	private LocalDate cancelledDateForRfq;

	private String orderType = "Export";
//	private String deliveryAddress1;

	private String orderStatus = "Open";

	private String deliveryNoteStatus = "Open";

	private String inoviceStatus = "Open";

	@Transient
	private LocalDate fromDate;

	@Transient
	private LocalDate toDate;

	@Transient
	private List<RfqDetail> rfqDetails;
	@Transient
	private List<RfqDetailBackups> rfqDetailBackups;
	private Long version;

}
