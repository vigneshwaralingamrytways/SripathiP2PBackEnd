package com.rytways.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class CustomerMaster extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long id;
	private String customerName;
	private String customerAddress;
	private String customerType;
	private String customerCode;
	private Long dealerId;
	// private Long consigneeId; // To be Deleted
	// private Long customerId;
	private String country;
	private String region;
	private String pan;
	private String customerGst;
	private String mobileNo;
	private String emailId;
	private String customerCategory;
	private String customerSegment;
	private String paymentTerms;
	private String incoTerms;
	private String ledgerName;
	private boolean isActive;
	private String contactPerson;
	private String custState;
	private String custStatus; // Created, Email Verified, On Boarded, Inactive
	private String otpVerified = "No"; // default is "No"
	private String mobOtpVerified = "No";
	private String pincode;
	private String creditLimitValue;
	private String kycStatus;
	private String kycApprovedBy;
	private LocalDate kycApprovedDate;
	private LocalDate kycExpiryDate;
	private String bankName;
	private String bankUserName;

	private String disclaimer = "No";
	private String discountStructure = "Yes";
	private String priceList = "Yes";

	private String ifscCode;
	private String accountNo;

//    private String priceType;

//    private String acknowledgedByForPriceList;
//    
//    private LocalDateTime acknowledgedOnForPriceList;

	private String sezCustomer = "No";
	
//	private String 

	private Integer userId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "userId", nullable = false, insertable = false, updatable = false)
	private Users user;

	private Integer cashDiscountDays;

	@Transient
	private String otp;

}

//package com.rytways.model;
//
//
//import javax.persistence.Entity;
//import javax.persistence.GeneratedValue;
//import javax.persistence.GenerationType;
//import javax.persistence.Id;
//
//import org.hibernate.annotations.GenericGenerator;
//
//import lombok.Getter;
//import lombok.Setter;
//
//@Getter
//@Setter
//@Entity
//public class CustomerMaster extends BaseEntity {
//
//	@Id
//	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
//	@GenericGenerator(name = "native", strategy = "native")
//    private Long id;
//    private String customerName;
//    private String customerAddress;
//    private String customerType;
//    private String customerCode;
//    private Long dealerId;
//   // private Long consigneeId; // To be Deleted
//   // private Long customerId;
//    private String country;
//    private String region;
//    private String pan;
//    private String customerGst;
//    private String mobileNo;
//    private String emailId;
//    private String customerCategory;
//    private String customerSegment;
//    private String paymentTerms;
//    private String incoTerms;
//    private String ledgerName;
//    private boolean isActive;
//    private String contactPerson;
//    private String custState;
//    
//
//    
//}
