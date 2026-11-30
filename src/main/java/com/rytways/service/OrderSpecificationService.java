package com.rytways.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.OrderSpecification;
import com.rytways.repository.OrderSpecificationRepo;

@Service
public class OrderSpecificationService {

	@Autowired
	private OrderSpecificationRepo orderSpecificationRepo;

	public OrderSpecification getSpecsBasedOnOrderType(OrderSpecification orderSpecification) {
		OrderSpecification getSpecs = orderSpecificationRepo.findByOrderTypeAndProductCategoryIdAndModeOfPacking(
				orderSpecification.getOrderType(),
				orderSpecification.getProductCategoryId(),
				orderSpecification.getModeOfPacking());
		if(getSpecs == null)
			throw new IllegalArgumentException("Data Not Found..");
	   
		return getSpecs;
	}

//	public Map<String, Object> getSpecsBasedOnOrderType(OrderSpecification orderSpecification) {
//		return orderSpecificationRepo.findByOrderTypeAndProductCategoryIdAndModeOfPacking(
//				orderSpecification.getOrderType(),
//				orderSpecification.getProductCategoryId(),
//				orderSpecification.getModeOfPacking());
//	}
}
