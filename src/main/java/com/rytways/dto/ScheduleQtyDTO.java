package com.rytways.dto;

import java.util.List;

import com.rytways.model.CoDetail;
import com.rytways.model.CoDetailDiscount;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ScheduleQtyDTO {

	private String deliveryTerms;

	private String remarks;

	private String paymentTerms;

	private String paymentNote;

	private List<CoDetail> reviewOrders;
	
	private List<CoDetailDiscount> coDetailDiscount;
}
