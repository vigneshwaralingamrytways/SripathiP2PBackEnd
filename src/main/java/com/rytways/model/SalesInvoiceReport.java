package com.rytways.model;

import javax.persistence.Transient;
import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;

import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
public class SalesInvoiceReport extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private Long id;

	private LocalDate orderDate;

	private String unit;

	private Long dealerDirectCustomer;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "dealerDirectCustomer", nullable = true, insertable = false, updatable = false)
	private CustomerMaster dealers;

	private Long customer;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "customer", nullable = true, insertable = false, updatable = false)
	private CustomerMaster customers;

	private BigDecimal bookedQty;

	private BigDecimal invoicedQty;

	@Transient
	private LocalDate fromDate;

	@Transient
	private LocalDate toDate;

}
