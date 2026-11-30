package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.DiscountTypeMaster;
import com.rytways.service.DiscountTypeMasterService;

@RestController
@RequestMapping("/discountMaster")
public class DiscountTypeMasterController {

	@Autowired
	private DiscountTypeMasterService discountTypeMasterService;

	@PostMapping("/loadDiscountType")
	public ResponseEntity<List<DiscountTypeMaster>> loadDiscountType() {
		return new ResponseEntity<List<DiscountTypeMaster>>(discountTypeMasterService.loadDiscountType(),
				HttpStatus.OK);
	}

	@PostMapping("/loadDiscountTypeDTO")
	public ResponseEntity<List<LoadOptionsDto>> loadDiscountTypeDTO() {
		return new ResponseEntity<List<LoadOptionsDto>>(discountTypeMasterService.loadDiscountTypeDTO(), HttpStatus.OK);
	}

	@PostMapping("/createDiscountType")
	public ResponseEntity<DiscountTypeMaster> createDiscountType(@RequestBody DiscountTypeMaster discountTypeMaster) {
		return new ResponseEntity<DiscountTypeMaster>(discountTypeMasterService.createDiscountType(discountTypeMaster),
				HttpStatus.OK);
	}

	@PostMapping("/searchDiscountType")
	public ResponseEntity<List<DiscountTypeMaster>> searchDiscountType(
			@RequestBody DiscountTypeMaster discountTypeMaster) {
		return new ResponseEntity<List<DiscountTypeMaster>>(
				discountTypeMasterService.searchDiscountType(discountTypeMaster), HttpStatus.OK);
	}
}
