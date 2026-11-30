package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.RequestDiscountSlab;
import com.rytways.service.RequestDiscountSlabService;

@RequestMapping("/requestDiscountSlab")
@RestController
public class RequestDiscountSlabController {

	@Autowired
	private RequestDiscountSlabService requestDiscountSlabService;

	@PostMapping("/create")
	private ResponseEntity<RequestDiscountSlab> create(@RequestBody RequestDiscountSlab requestDiscountSlab) {
		return new ResponseEntity<RequestDiscountSlab>(requestDiscountSlabService.create(requestDiscountSlab),
				HttpStatus.OK);
	}

	@PostMapping("/findByRequestDiscountDetailId/{requestDiscountDetailId}")
	private ResponseEntity<List<RequestDiscountSlab>> findByRequestDiscountDetailId(
			@PathVariable Long requestDiscountDetailId) {
		return new ResponseEntity<List<RequestDiscountSlab>>(
				requestDiscountSlabService.findByRequestDiscountDetailId(requestDiscountDetailId), HttpStatus.OK);
	}
	
	@PostMapping("/delete")
	private ResponseEntity<String> delete(@RequestBody RequestDiscountSlab requestDiscountSlab) {
		return new ResponseEntity<String>(requestDiscountSlabService.delete(requestDiscountSlab),
				HttpStatus.OK);
	}
}
