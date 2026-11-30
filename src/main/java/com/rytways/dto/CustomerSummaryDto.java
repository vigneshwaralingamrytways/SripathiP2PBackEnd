package com.rytways.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomerSummaryDto {

	private String unit;
	private LocalDate fromDate;
	private LocalDate toDate;
	private String customerName;
	private BigDecimal bookedQty = BigDecimal.ZERO;
	private BigDecimal planned = BigDecimal.ZERO;
	private BigDecimal produced = BigDecimal.ZERO;
	private BigDecimal converted = BigDecimal.ZERO;
	private BigDecimal finished = BigDecimal.ZERO;
	private BigDecimal dispatched = BigDecimal.ZERO;
	private String region;

	public CustomerSummaryDto(String customerName) {
		this.customerName = customerName;
	}
}
