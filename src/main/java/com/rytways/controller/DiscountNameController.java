package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.DiscountNameMaster;
import com.rytways.service.DiscountNameService;

@RestController
@RequestMapping("/discountName")
public class DiscountNameController {

	@Autowired
	private DiscountNameService discountNameService;

	@PostMapping("/getAllDiscountName")
	public ResponseEntity<List<LoadOptionsStringDto>> getAllDiscountName() {
		return new ResponseEntity<List<LoadOptionsStringDto>>(discountNameService.getAllDiscountName(), HttpStatus.OK);
	}

	@PostMapping("/create")
	public ResponseEntity<DiscountNameMaster> getAllDiscountName(@RequestBody DiscountNameMaster discountNameMaster) {
		return new ResponseEntity<DiscountNameMaster>(discountNameService.create(discountNameMaster),
				HttpStatus.OK);
	}
}
