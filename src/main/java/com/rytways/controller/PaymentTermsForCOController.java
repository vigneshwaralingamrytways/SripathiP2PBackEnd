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
import com.rytways.model.PaymentTermsForCO;
import com.rytways.service.PaymentTermsForCOService;

@RestController
@RequestMapping("/paymentTermsForCO")
public class PaymentTermsForCOController {

	@Autowired
	private PaymentTermsForCOService paymentTermsForCOService;

	@PostMapping("/loadInitialData")
	public ResponseEntity<List<PaymentTermsForCO>> loadInitialData() {
		return new ResponseEntity<List<PaymentTermsForCO>>(paymentTermsForCOService.loadInitialData(), HttpStatus.OK);
	}

	@PostMapping("/getAllPaymentTerms")
	public ResponseEntity<List<LoadOptionsStringDto>> getAllPaymentTerms() {
		return new ResponseEntity<List<LoadOptionsStringDto>>(paymentTermsForCOService.getAllPaymentTerms(),
				HttpStatus.OK);
	}

	@PostMapping("/getPaymentTermsByOrderType/{orderType}")
	public ResponseEntity<List<PaymentTermsForCO>> getPaymentTermsByOrderType(@PathVariable String orderType) {
		return new ResponseEntity<List<PaymentTermsForCO>>(
				paymentTermsForCOService.getPaymentTermsByOrderType(orderType), HttpStatus.OK);
	}

	@PostMapping("/create")
	public ResponseEntity<PaymentTermsForCO> createNewPaymentTermsForCO(
			@RequestBody PaymentTermsForCO paymentTermsForCO) {
		return new ResponseEntity<PaymentTermsForCO>(
				paymentTermsForCOService.createNewPaymentTermsForCO(paymentTermsForCO), HttpStatus.OK);
	}

	@PostMapping("/search")
	public ResponseEntity<List<PaymentTermsForCO>> searchPaymentTerms(
			@RequestBody PaymentTermsForCO paymentTermsForCO) {
		return new ResponseEntity<List<PaymentTermsForCO>>(
				paymentTermsForCOService.searchPaymentTerms(paymentTermsForCO), HttpStatus.OK);
	}

}
