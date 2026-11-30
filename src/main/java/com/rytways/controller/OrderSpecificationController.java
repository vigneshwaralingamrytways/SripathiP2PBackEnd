package com.rytways.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.OrderSpecification;
import com.rytways.service.OrderSpecificationService;

@RequestMapping("/orderSpecification")
@RestController
public class OrderSpecificationController {

	@Autowired
	private OrderSpecificationService orderSpecificationService;
	
//	@PostMapping("/getSpecsBasedOnOrderType")
//	ResponseEntity<Map<String, Object>> getSpecsBasedOnOrderType(@RequestBody com.rytways.model.OrderSpecification OrderSpecification){
//		return new ResponseEntity<Map<String,Object>>(orderSpecificationService.getSpecsBasedOnOrderType(OrderSpecification),HttpStatus.OK);
//	}
	
	@PostMapping("/getSpecsBasedOnOrderType")
	ResponseEntity<OrderSpecification> getSpecsBasedOnOrderType(@RequestBody OrderSpecification OrderSpecification){
		return new ResponseEntity<OrderSpecification>(orderSpecificationService.getSpecsBasedOnOrderType(OrderSpecification),HttpStatus.OK);
	}
}
