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

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class RequestDiscountHeader extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long requestDiscountId;

	private Long customer;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "customer", nullable = true, insertable = false, updatable = false)
	private CustomerMaster customers;

	// , cascade = CascadeType.ALL
	private Long dealerDirectCustomer;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "dealerDirectCustomer", nullable = true, insertable = false, updatable = false)
	private CustomerMaster dealers;

	private Long productCategoryId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "productCategoryId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private ProductGroupMaster productGroupMaster;

	private String discountName;

	private String discountName1;

	private LocalDate applicableFromDate;

	private LocalDate applicableToDate;

	private LocalDate requestDate = LocalDate.now();

	@Lob
	private String reasonForTheDiscount;

	private Long requestDiscountStatusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "requestDiscountStatusId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private RequestDiscountStatus requestDiscountStatus;

	private Long requestDiscountApprovalStatusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "requestDiscountApprovalStatusId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private RequestDiscountApprovalStatus requestDiscountApprovalStatus;

	private String approvedBy;

	private LocalDateTime approvedOn;

	private String publishedBy;

	private LocalDateTime publishedOn;

	private String acknowledgedBy;

	private LocalDateTime acknowledgedOn;

	@Lob
	private String cancelRemarks;

	private String cancelledBy;

	private LocalDateTime cancelledOn;

	private String formNo;

	private int version;

	private String discountType;

	private Long dispatchLocationGroupId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "dispatchLocationGroupId", referencedColumnName = "id", insertable = false, updatable = false)
	private DispatchLocationGroupMaster dispatchLocationGroupMaster;

	private String isConditional;

	@Transient
	private String isAllApproved = "Yes";

	@Transient
	private LocalDate fromDate;

	@Transient
	private LocalDate toDate;

	@Transient
	private List<LocalDate> orderDates;
	
	@Transient
	private List<Long> coDetailIds;
}
