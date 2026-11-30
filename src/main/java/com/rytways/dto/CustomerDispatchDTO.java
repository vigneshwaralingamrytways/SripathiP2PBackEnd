package com.rytways.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDispatchDTO {

    private Long customerId;

    private Long dealerId;

    private String customerName;

    private String dealerName;

    private BigDecimal dispatchPlanQty;

    private BigDecimal earlyQty;
    
    private BigDecimal advanceEarlyQty;

    private BigDecimal onTimeQty;

    private BigDecimal lateQty;

    private BigDecimal totalDispatchedQty;

    private BigDecimal pendingQty;
    
    private BigDecimal backLogQty;
}