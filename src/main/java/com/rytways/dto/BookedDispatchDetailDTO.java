package com.rytways.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookedDispatchDetailDTO {
	private String dispatchNo;
	private Long dispatchOrderHdrId;
	private Long dispatchOrderDetailsId;
	private LocalDate dispatchDate;
	private String customer;
	private String poNumber;
	private String orderId;
	private BigDecimal orderQty;
	private String product;
	private BigDecimal gsm;
	private String size;
	private BigDecimal sizeA;
	private BigDecimal sizeB;
	private BigDecimal balanceQty;
	private BigDecimal plannedQty;
	private BigDecimal backQty;
	private BigDecimal middleQty;
	private BigDecimal frontQty;
}