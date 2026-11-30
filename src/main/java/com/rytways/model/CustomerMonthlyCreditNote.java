package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class CustomerMonthlyCreditNote extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private Long customerId;

	private Long dealerId;

	private Long productId;

	@Column(precision = 18, scale = 2)
	private BigDecimal gsm;

	@Column(precision = 18, scale = 3)
	private BigDecimal totalQty;

	@Column(precision = 18, scale = 2)
	private BigDecimal totalAmount;

	@Column(precision = 18, scale = 2)
	private BigDecimal totalDiscountAmount;

	@Column(precision = 18, scale = 2)
	private BigDecimal nsr;

	private int month;

	private int year;
}
