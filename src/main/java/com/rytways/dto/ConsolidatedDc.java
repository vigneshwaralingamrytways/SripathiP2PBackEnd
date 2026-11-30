package com.rytways.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConsolidatedDc {

	private String proformaNo;

	private LocalDate proformaDate;

	private String dealerName;

	private String consignee;

	private String groupName;

	private BigDecimal quantity;

	private BigDecimal proformaQty;
}
