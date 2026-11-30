package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.WeighBridgeDetails;
import com.rytways.service.WeighBridgeDetailService;

@RestController
@RequestMapping("/weightBridgeDetails")
public class WeighBridgeDetailsController {

	@Autowired
	private WeighBridgeDetailService weighBridgeDetailService;

	@PostMapping("/loadInitialData")
	public ResponseEntity<List<WeighBridgeDetails>> loadInitialData() {
		return new ResponseEntity<List<WeighBridgeDetails>>(weighBridgeDetailService.loadInitialData(), HttpStatus.OK);
	}

	@PostMapping("/create")
	public ResponseEntity<WeighBridgeDetails> createWeighBridgeDetails(@RequestBody WeighBridgeDetails weighBridgeDetails) {
		return new ResponseEntity<WeighBridgeDetails>(weighBridgeDetailService.createWeighBridgeDetails(weighBridgeDetails),
				HttpStatus.OK);
	}

	@PostMapping("/search")
	public ResponseEntity<List<WeighBridgeDetails>> searchWeighBridgeDetails(
			@RequestBody WeighBridgeDetails weighBridgeDetails) {
		return new ResponseEntity<List<WeighBridgeDetails>>(
				weighBridgeDetailService.searchWeighBridgeDetails(weighBridgeDetails), HttpStatus.OK);
	}
}
