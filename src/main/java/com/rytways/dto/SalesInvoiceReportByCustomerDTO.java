package com.rytways.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class SalesInvoiceReportByCustomerDTO {

	private String unit;
	private LocalDate orderDate;
	private Long dealerDirectCustomer;
	private String dealerName; // ? instead of entity
	private Long customer;
	private String customerName; // ? instead of entity
	private BigDecimal bookedQty;
	private BigDecimal invoicedQty;
}
