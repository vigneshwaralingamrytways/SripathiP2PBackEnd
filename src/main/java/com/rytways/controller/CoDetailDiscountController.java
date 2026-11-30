package com.rytways.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.CoDetailDiscount;
import com.rytways.model.RequestDiscountHeader;
import com.rytways.service.CoDetailDiscountService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/coDetailDiscount")
@RequiredArgsConstructor
public class CoDetailDiscountController {

	private final CoDetailDiscountService service;

	@PostMapping("/getDiscounts")
	public ResponseEntity<List<CoDetailDiscount>> getDiscounts(@RequestBody RequestDiscountHeader hdr) {
		List<CoDetailDiscount> CoDiscounts = service.getDiscounts(hdr);
		return new ResponseEntity<>(CoDiscounts, HttpStatus.OK);
	}

}
