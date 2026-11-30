package com.rytways.dto;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequestDiscountDetailTransactionDTO {

	private Long requestDiscountId;
	private String field;
	private Object oldValue;
	private Object newValue;
	private LocalDate changedOn;
	private String changedTime;
	private String modifiedBy;
	
}
