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
public class GsmWiseDetailsDTO {

	private String unit;
	private String product;
	private BigDecimal gsm;
	private String customerName;
	private BigDecimal bookedQty = BigDecimal.ZERO;
	private BigDecimal planned = BigDecimal.ZERO;
	private BigDecimal produced = BigDecimal.ZERO;
	private BigDecimal converted = BigDecimal.ZERO;
	private BigDecimal dispatched = BigDecimal.ZERO;
	private BigDecimal finished = BigDecimal.ZERO;
	private LocalDate fromDate;
	private LocalDate toDate;
	
	public GsmWiseDetailsDTO(String product, BigDecimal gsm) {
        this.product = product;
        this.gsm = gsm;
    }

	public GsmWiseDetailsDTO(BigDecimal gsm) {
		this.gsm =gsm;
	}
}
