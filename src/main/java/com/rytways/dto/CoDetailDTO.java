package com.rytways.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.Column;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CoDetailDTO {

	private String productQuality;

	private BigDecimal gsm;

	private BigDecimal sizeA;

	private BigDecimal sizeB;

	private String modeOfPacking; 
	
	private BigDecimal quantity;
	
	private Double stdPrice;
	
	private String orderId;
	
	private LocalDate orderDate;
	
	private BigDecimal reamWeight;	
}
