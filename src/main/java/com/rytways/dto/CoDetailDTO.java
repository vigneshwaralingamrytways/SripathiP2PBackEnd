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
public class CoDetailDTO {

	private String productQuality;

	private BigDecimal gsm;

	private BigDecimal sizeA;

	private BigDecimal sizeB;

	private String modeOfPacking; 
	
	private BigDecimal quantity;
	private BigDecimal balanceQty;
	
	private Double stdPrice;
	
	private String orderId;
	
	private LocalDate ccDate;
	private String poNumber;
	private LocalDate poDate;
	
	private String customerName;
	private Long coDetailId;
	private Long dispatchOrderDetailsId;
	private BigDecimal  doQty ;
	private LocalDate poFromDate;
	private LocalDate poToDate;
}
