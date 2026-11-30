package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;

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
public class InvoicePayment extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private Long invoiceId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "invoiceId", insertable = false, updatable = false,nullable = false)
	private InvoiceHdr invoiceHdr;
	
	private BigDecimal paidAmount;
	
	private String paymentType;
	
	private String paymentReference;
	
	private LocalDate paidDate;
}
