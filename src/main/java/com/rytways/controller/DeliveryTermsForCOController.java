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

import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.DeliveryTermsForCO;
import com.rytways.service.DeliveryTermsForCOService;

@RequestMapping("/deliveryTermsForCo")
@RestController
public class DeliveryTermsForCOController {

	@Autowired
	private DeliveryTermsForCOService deliveryTermsForCOService;

	@PostMapping("/loadInitialData")
	public ResponseEntity<List<DeliveryTermsForCO>> loadInitialData() {
		return new ResponseEntity<List<DeliveryTermsForCO>>(deliveryTermsForCOService.loadInitialData(), HttpStatus.OK);
	}

	@PostMapping("/getDeliveryTermsByOrderType/{orderType}")
	public ResponseEntity<List<LoadOptionsStringDto>> getDeliveryTermsByOrderType(@PathVariable String orderType) {
		return new ResponseEntity<List<LoadOptionsStringDto>>(deliveryTermsForCOService.getDeliveryTermsByOrderType(orderType),
				HttpStatus.OK);
	}

	@PostMapping("/create")
	public ResponseEntity<DeliveryTermsForCO> createDeliveryTerms(@RequestBody DeliveryTermsForCO deliveryTermsForCO) {
		return new ResponseEntity<DeliveryTermsForCO>(deliveryTermsForCOService.createDeliveryTerms(deliveryTermsForCO),
				HttpStatus.OK);
	}

	@PostMapping("/search")
	public ResponseEntity<List<DeliveryTermsForCO>> searchDeliveryTerms(
			@RequestBody DeliveryTermsForCO deliveryTermsForCO) {
		return new ResponseEntity<List<DeliveryTermsForCO>>(
				deliveryTermsForCOService.searchDeliveryTerms(deliveryTermsForCO), HttpStatus.OK);
	}

}
