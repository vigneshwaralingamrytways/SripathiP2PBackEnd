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
public class UnitWiseDispatchDTO {

	private String unit;

	private BigDecimal dispatchPlanQty;

	private BigDecimal earlyQty;

	private BigDecimal advanceEarlyQty;

	private BigDecimal onTimeQty;

	private BigDecimal lateQty;

	private BigDecimal totalDispatchedQty;

	private BigDecimal pendingQty;

	private BigDecimal backLogQty;
	private BigDecimal backLogQtyByGivenDate;
}
