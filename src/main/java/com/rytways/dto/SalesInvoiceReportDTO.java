package com.rytways.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class SalesInvoiceReportDTO {

	private String unit;

	private BigDecimal bookedQty;

	private BigDecimal invoicedQty;
}
