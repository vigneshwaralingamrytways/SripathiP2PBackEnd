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
public class ProductDetailsDTO {

	private String unit;
	private String product;
	private BigDecimal bookedQty = BigDecimal.ZERO;
	private BigDecimal planned= BigDecimal.ZERO;
	private BigDecimal produced= BigDecimal.ZERO;
	private BigDecimal converted= BigDecimal.ZERO;
	private BigDecimal dispatched= BigDecimal.ZERO;
	private BigDecimal finished= BigDecimal.ZERO;
	private LocalDate fromDate;
	private LocalDate toDate;
	private String customerName;
	private String region;

    public ProductDetailsDTO(String customerName, String productName) {
        this.customerName = customerName;
        this.product = productName;
    }
    
    public ProductDetailsDTO(String productName) {
        this.product = productName;
    }
}
