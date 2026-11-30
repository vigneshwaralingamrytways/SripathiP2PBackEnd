package com.rytways.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceDTO {

	private BigDecimal invoiceWeight;
	
	private String supplierName;
	
	private String invoiceNo;
}
