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

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class SoHdr extends BaseEntity {

	@Id
	@GeneratedValue(generator = "native", strategy = GenerationType.AUTO)
	@GenericGenerator(name = "native", strategy = "native")
	private Long rowId;

	private String orderId; // order No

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

	@OneToMany(mappedBy = "soHdr", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
	private List<SoDetail> soDetails;

	private String paymentNote;

	private Integer createdBy;

	private String deliveryTerms;

	private String approvedBy;

	private String confirmedBy;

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
	
	private String soNo;
	
	private LocalDate ccDate;
	
	private Long coHdrId;
	
	private String userType;

	@Transient
	private LocalDate fromDate;
	@Transient
	private LocalDate toDate;
	@Transient
	private List<String> byUnits;
}
