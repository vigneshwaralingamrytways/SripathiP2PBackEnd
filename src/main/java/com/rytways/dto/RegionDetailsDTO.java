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
public class RegionDetailsDTO {

	private String unit;
	private String region;
	private LocalDate fromDate;
	private LocalDate toDate;
	private BigDecimal bookedQty;
	private BigDecimal planned;
	private BigDecimal produced;
	private BigDecimal converted;
	private BigDecimal dispatched;
	private BigDecimal finished;
}
