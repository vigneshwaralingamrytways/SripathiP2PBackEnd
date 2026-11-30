package com.rytways.dto;

import java.util.List;

import com.rytways.model.CoDetail;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerOrderPriceDTO {

    private String billTo;
	
	private Long dealerDirectCustomer;
	
	private Long customer;
	
	private Long productCategoryId;
	
	private List<CoDetail> coDetails;
}
