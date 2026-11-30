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
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class QcComplaintHdr extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long id;

	private String resendReason;

	private String complaintId;

	private String departmentId;

	private String departmentName;

	private LocalDate complaintDate = LocalDate.now();

	private Long natureOfComplaintId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "natureOfComplaintId", referencedColumnName = "id", nullable = false, updatable = false, insertable = false)
	private NatureOfComplaint natureOfComplaint;

	private String newNatureOfComplaint;

	private String customerVisit;

	@Lob
	private String complaintDescription;
	private String invoiceNo;
	private Long invoiceId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "invoiceId", nullable = false, updatable = false, insertable = false)
	private InvoiceHdr invoiceHdr;

	private Long complaintStatusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "complaintStatusId", referencedColumnName = "id", nullable = false, updatable = false, insertable = false)
	private QcComplaintStatusMaster complaintStatusMaster;

//	@OneToMany(mappedBy = "qcComplaintHdr", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
//	private List<QcComplaintDetails> qcComplaintDetails;

	private String approvedBy;

	private LocalDateTime approvedOn;

	@Lob
	private String approvalRemarks;

	private String acknowledgedBy;

	private LocalDateTime acknowledgedOn;

	private String cancelledBy;

	private LocalDateTime cancelledOn;

	@Lob
	private String cancelledRemarks;

	private String rejectedBy;

	private LocalDateTime rejectedOn;

	@Lob
	private String rejectedReason;

	private LocalDateTime lastCommentAlertSentOn;

	// Complaint Detail
	private Long invoiceItemId;

	private String orderId;

	private Long rowId; // Co Detail Id

	private LocalDate orderDate;

	private String productQuality;

	@NotNull(message = "GSM is required")
	@Column(precision = 10, scale = 1)
	private BigDecimal gsm;

	@Column(precision = 10, scale = 1)
	private BigDecimal sizeA;

	@Column(precision = 10, scale = 1)
	private BigDecimal sizeB;

	@Column(precision = 10, scale = 4)
	private BigDecimal sizeA1;

	@Column(precision = 10, scale = 4)
	private BigDecimal sizeB1;

	private String modeOfPacking;

	@NotNull(message = "Quantity is required")
	@Column(precision = 10, scale = 3)
	private BigDecimal quantity;

	private String pckType;

	private Double stdPrice;

	private Double newPrice;

	private Double dealerDiscount;

	private Double addDiscount;

	private Double gst = Double.valueOf(12);

	private Long productId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "productId", referencedColumnName = "id", insertable = false, nullable = false, updatable = false)
	private ProductCatalog product;

	private Double netAmt;

	private Double totalAmt;

	private BigDecimal additionalNoOfReams;

	private Double cgst;

	private Double sgst;

	private Double igst;

	@Column(precision = 10, scale = 1)
	private BigDecimal noOfreels;

	@Column(precision = 10, scale = 2)
	private BigDecimal reelWeight;

	@Column(precision = 10, scale = 2)
	private BigDecimal reamWeight;

	@Column(precision = 10, scale = 1)
	private BigDecimal noOfReams;

	@Column(precision = 10, scale = 1)
	private BigDecimal noOfBundles;

	@Column(precision = 10, scale = 3)
	private BigDecimal invoicedQty;

	@Column(precision = 10, scale = 3)
	private BigDecimal balanceQty;

	@Column(precision = 10, scale = 2)
	private BigDecimal bundleWeight;

	@Column(precision = 10, scale = 2)
	private BigDecimal loadedWeight;

	@Column(precision = 10, scale = 3)
	private BigDecimal consumedQty;

	@Column(precision = 10, scale = 3)
	private BigDecimal complaintQty;

	@Column(precision = 10, scale = 2)
	private BigDecimal customerClaimVal;

	private String salesLedger;

	private String stockItem;

	private String godown;

	private String batchName;

	private Double rate;

	private BigDecimal tcs;

	private String ro;

	private String ledgerName;

	private Double ledgerAmount;

	private String narration;

	private String lotNo;

	private String uom;

	private String hsncode;

	@Transient
	private String comment;

	@Transient
	private String processType;

	@Transient
	private Long processTypeId;

	@Transient
	private String unit;

	@Transient
	private String creditNote;

	@Transient
	private BigDecimal creditNoteAmount;

	@Transient
	private Long complaintDetailId;

	@Transient
	private Long customer;

	@Transient
	private Long dealerDirectCustomer;

	@Transient 
	private List<QcComplaintDetails> qcComplaintDetails;

	@Transient
	private LocalDate fromDate;

	@Transient
	private LocalDate toDate;

	@Transient
	private String userType;
	@Transient
	private String showInitialClose;
	@Transient
	private String InitialCancell;
	private BigDecimal totalClaimVal;
	private String ceoApproveNeed;
	private String ceoApproved;

}
