package com.rytways.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderDispatchReportUnitSummaryDto {

	private String unit;

	private BigDecimal dispatchPlanQty = BigDecimal.ZERO;
	private BigDecimal dispatchedQty = BigDecimal.ZERO;
	private BigDecimal onTimeDispatchQty = BigDecimal.ZERO;
	private BigDecimal lateDeliveryQty = BigDecimal.ZERO;
	private BigDecimal earlyDeliveryQty = BigDecimal.ZERO;
}
