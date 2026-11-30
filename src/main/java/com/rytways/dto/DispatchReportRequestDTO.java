package com.rytways.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
public class DispatchReportRequestDTO {

    private LocalDate fromDate;

    private LocalDate toDate;

    private String unit;

    private Long customerId;

    private Long dealerId;
}
