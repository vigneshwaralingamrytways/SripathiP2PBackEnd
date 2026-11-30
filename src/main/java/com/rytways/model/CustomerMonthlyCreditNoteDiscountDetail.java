package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class CustomerMonthlyCreditNoteDiscountDetail extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

//	private Long customerMonthlyCreditNoteId;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "customerMonthlyCreditNoteId")
	private CustomerMonthlyCreditNote customerMonthlyCreditNote;

	private Long discountId;

	private String discountName;

	@Column(precision = 18, scale = 2)
	private BigDecimal discountAmount;
}
