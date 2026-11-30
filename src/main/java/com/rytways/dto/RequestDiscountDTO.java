package com.rytways.dto;

import com.rytways.model.RequestDiscountDetail;
import com.rytways.model.RequestDiscountDetailTransaction;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequestDiscountDTO {
  
	private RequestDiscountDetail requestDiscountDetail;
	private RequestDiscountDetailTransaction requestDiscountDetailTransaction;
}
