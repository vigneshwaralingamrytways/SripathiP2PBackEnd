package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class DispatchReportTracking extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long id;

	private Long coDetailId; //

	private String unit;

	private String poNumber;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate purchaseDate;

	private String deliveryAddress;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate indentDate;

	private String indentNo;

	private String orderId;

	private String itemCode;

	private Long productId;

	private String billTo;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "productId", referencedColumnName = "id", insertable = false, nullable = false, updatable = false)
	private ProductCatalog product;

	private Long dealerDirectCustomer;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "dealerDirectCustomer", nullable = true, insertable = false, updatable = false)
	private CustomerMaster dealers;

	private Long customer;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "customer", nullable = true, insertable = false, updatable = false)
	private CustomerMaster customers;

	@NotNull(message = "GSM is required")
	@Column(precision = 10, scale = 1)
	private BigDecimal gsm;

	@Column(precision = 10, scale = 1)
	private BigDecimal sizeA;

	@Column(precision = 10, scale = 1)
	private BigDecimal sizeB;

	@NotNull(message = "Quantity is required")
	@Column(precision = 10, scale = 3)
	private BigDecimal quantity;

	private LocalDate ccDate;

	@Column(precision = 18, scale = 3)
	private BigDecimal plannedQty;

	@Column(precision = 18, scale = 3)
	private BigDecimal producedQty;

	@Column(precision = 18, scale = 3)
	private BigDecimal convertedQty;

	@Column(precision = 18, scale = 3)
	private BigDecimal finishedQty;

	@Column(precision = 18, scale = 3)
	private BigDecimal dispatchedQty;

	@Column(precision = 18, scale = 3)
	private BigDecimal stock;

	@Column(precision = 18, scale = 3)
	private BigDecimal wipQty;

	private String status = "Open";
	
	private String closedBy;
	
	private LocalDate closedOn;

	@Transient
	private LocalDate fromDate;

	@Transient
	private LocalDate toDate;
	//newly added
	@Transient
	private LocalDate poFromDate;

	@Transient
	private LocalDate poToDate;

	@Transient
	private LocalDate ccFromDate;

	@Transient
	private LocalDate ccToDate;
}
