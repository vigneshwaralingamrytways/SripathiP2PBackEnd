package com.rytways.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookedDispatchScreenDTO {
    private String dispatchNo;
    private LocalDate dispatchDate;
    private String invoiceNo;
    private LocalDate invoiceDate;
    private BigDecimal totalPlannedQty;
    private BigDecimal netWeight;
}