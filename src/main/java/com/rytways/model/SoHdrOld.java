package com.rytways.model;

import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class SoHdrOld extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long rowId;

	private Integer approvedBy;

	private LocalDate approvedDate;
	
	private Integer customerId;

	@Column(name = "po_no", length = 45)
	private String poNo;
	
	@Column(length = 90)
	private String customerCode;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "customerCode",nullable = true,insertable = false,updatable = false)
	private CustCodeId customers;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate poDate; // to be deleted

	@Column(name = "so_id", length = 25)
	private String soId;

	@Column(name = "indent_no", length = 25)
	private String indentNo;

	private LocalDate indentDate;
	
	private Integer companyId;
	
	@Column(name = "unit", length = 15)
	private String unit;
	
	@Transient
	private LocalDate fromDate;
	
	@Transient
	private LocalDate toDate;

}

//package com.rytways.model;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.List;
//
//import javax.persistence.CascadeType;
//import javax.persistence.Column;
//import javax.persistence.Entity;
//import javax.persistence.FetchType;
//import javax.persistence.GeneratedValue;
//import javax.persistence.GenerationType;
//import javax.persistence.Id;
//import javax.persistence.JoinColumn;
//import javax.persistence.ManyToOne;
//import javax.persistence.OneToOne;
//import javax.persistence.Transient;
//
//import org.hibernate.annotations.GenericGenerator;
//
//import com.fasterxml.jackson.annotation.JsonFormat;
//
//import lombok.Getter;
//import lombok.Setter;
//
//@Getter
//@Setter
//@Entity
//public class SoHdr extends BaseEntity {
//
//	@Id
//	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
//	@GenericGenerator(name = "native", strategy = "native")
//	private Long rowId;
//
//	private Integer approvedBy;
//
//	private LocalDate approvedDate;
//	
//	private Integer customerId;
//
//	@Column(name = "po_no", length = 45)
//	private String poNo;
//	
//	@Column(length = 90)
//	private String customerCode;
//	
//	@ManyToOne(fetch = FetchType.EAGER)
//	@JoinColumn(name = "customerCode",nullable = true,insertable = false,updatable = false)
//	private CustCodeId customers;
//
//	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
//	private LocalDate poDate; // to be deleted
//
//	@Column(name = "so_id", length = 25)
//	private String soId;
//
//	@Column(name = "indent_no", length = 25)
//	private String indentNo;
//
//	private LocalDate indentDate;
//	
//	private Integer companyId;
//	
//	@Column(name = "unit", length = 15)
//	private String unit;
//
////	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
////	private LocalDate purchaseDate;
////
////	
//////	private String company; //
////	
////
////	// private String cutomerName;
////	private String address1;
////	private String gstNumber1;
////	// private String consignee;
////
//////	private Long dealerDirectCustomer;
////
////	@OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
////	@JoinColumn(name = "dealerDirectCustomer", nullable = true)
////	private CustomerMaster dealers;
////	// private String consigneeName;
////	private String address2;
////	private String gstNumber2;
////	private String deliveryAddress;
////	private String paymentTerms;
////	private String insurance;
////	private String orderType;
////
////	// private String comments;
////	// private Date ccd;
////	// @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
////	// private LocalDate ccDate;
////	// private String status;
////	private Long orderStatusId;
////
////	@OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
////	@JoinColumn(name = "orderStatusId", nullable = false, insertable = false, updatable = false)
////	private StatusMaster orderStatus;
////
////	private String remarks;
////
////	// @Convert(converter =OrderStatusConvertor.class)
////	// private OrderMasterStatus status=OrderMasterStatus.Select;
////
////	@OneToMany(mappedBy = "orderMaster", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
//////	    @JsonManagedReference
////	@JsonIgnoreProperties("orderMaster")
////	private List<OrderItem> orderItems;
////
////	// @Column(nullable = false)
////	private Integer createdBy;
////	
////	private Long orderId; // This will be set using the OrderIdService
//
//	// private int reviewedBy;
//
//	// private int approvedBy;
//
//	// primary key of user id will become foreign key here.
//	/*
//	 * @ManyToOne
//	 * 
//	 * @JsonBackReference
//	 * 
//	 * @JoinColumn(name="created_by", nullable = false) private Users users;
//	 */
//
//	@Transient
//	private LocalDate fromDate;
//	@Transient
//	private LocalDate toDate;
//	@Transient
//	private List<String> byUnits;
//
//	/*
//	 * String inputDateTime = "2024-02-24T11:18:14.278";
//	 * 
//	 * // Extract the date portion by splitting with "T" String datePart =
//	 * inputDateTime.split("T")[0];
//	 * 
//	 * // Parse the date string into a LocalDate object LocalDate localDate =
//	 * LocalDate.parse(datePart, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
//	 * 
//	 * System.out.println("Parsed LocalDate: " + localDate); }
//	 */
//}