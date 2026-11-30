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
public class SizeWiseDetailsDTO {

	private String unit;
	private String product;
	private BigDecimal gsm = BigDecimal.ZERO;
	private BigDecimal sizeA = BigDecimal.ZERO;
	private BigDecimal sizeB = BigDecimal.ZERO;
	private BigDecimal bookedQty = BigDecimal.ZERO;
	private BigDecimal planned = BigDecimal.ZERO;
	private BigDecimal produced = BigDecimal.ZERO;
	private BigDecimal converted = BigDecimal.ZERO;
	private BigDecimal dispatched = BigDecimal.ZERO;
	private BigDecimal finished = BigDecimal.ZERO;
	
	public SizeWiseDetailsDTO(BigDecimal sizeA,BigDecimal sizeB) {
		this.sizeA = sizeA;
		this.sizeB = sizeB;
	}
}
