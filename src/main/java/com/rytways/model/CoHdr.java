package com.rytways.model;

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
import javax.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
public class CoHdr extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private Long rowId;

	private String orderId; // order No

	private Long proformaInvoiceHdrId; // For Export Order

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "proformaInvoiceHdrId", nullable = true, insertable = false, updatable = false)
	private ProformaInvoiceHdr proformaInvoiceHdr;

	private String modeOfPackaging;

	private Long companyId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "companyId", nullable = true, insertable = false, updatable = false)
	private InvoiceCompanyMaster companyMaster;

	private String tolerance;

	private String toleranceType;

	private String companyLocation;

	private Long productCategoryId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "productCategoryId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private ProductGroupMaster productGroupMaster;

	private String billTo;

	private String company;

	private String unit;
//	@Column( length = 50)
//	@Size(max = 50, message = "Maximum 50 characters are allowed")
	private String poNumber;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate purchaseDate;

	private Long customer;

	@OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "customer", nullable = true, insertable = false, updatable = false)
	private CustomerMaster customers;

	private String address1;

	private String gstNumber1;

	private Long dealerDirectCustomer;

	@OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "dealerDirectCustomer", nullable = true, insertable = false, updatable = false)
	private CustomerMaster dealers;

	private String address2;

	private String gstNumber2;

	private String deliveryAddress;

	private String paymentTerms;

	private String insurance;

	private String orderType;

	private Long orderStatusId;

	@OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "orderStatusId", referencedColumnName = "statusId", nullable = false, insertable = false, updatable = false)
	private StatusMaster statusMaster;

	@Lob
	private String remarks;

	@OneToMany(mappedBy = "coHdr", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
	private List<CoDetail> coDetails;

	private String paymentNote;

//	private Integer createdBy;

	private String deliveryTerms;

	private String approvedBy;

	private String confirmedBy;

	@Lob
	private String consignee;

	private LocalDate approvedDate;

	private LocalDate confirmedDate;

	private String cancelRemarks;

	private String cancelledBy;

	private LocalDate cancelledDate;

	private String transportBy;

	private String policyNo;

	private String deliveryAddress1;

	private String reviewedBy;

	private LocalDate reviewedDate;

	private String createBy;

	private String gstNo;

	private String userType;

	private String dnStatus = "Open";

	private String invoiceStatus = "Open";

	private String isNoteBookOrder;// Yes or No

	@Transient
	private LocalDate fromDate;
	@Transient
	private LocalDate toDate;
	@Transient
	private List<String> byUnits;

	@Transient
	private List<Long> orderStatusIds;

	@Transient
	private boolean viewAllOrders = false;

	@Transient
	private List<CoDetailDiscount> coDetailDiscount;

}
