package com.rytways.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ConsolidatedInvoiceDTO {

    private Long dealerDirectCustomer;
    private String region;
    private Long productId;
    private BigDecimal gsm;
    private String packingType;
    private BigDecimal totalQty;
    private String unit;
    private Long customer;
}
