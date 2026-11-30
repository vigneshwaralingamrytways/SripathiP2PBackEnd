package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.BankDetailMaster;
import com.rytways.service.BankDetailMasterService;

@RestController
@RequestMapping("/bankDetails")
public class BankDetailMasterController {
	
	@Autowired
	BankDetailMasterService bankService;

	@PostMapping("/create")
	public ResponseEntity<?> createBankDetail(@RequestBody BankDetailMaster bankDetail) {
		try {
			BankDetailMaster savedBank = bankService.createBankDetail(bankDetail);
			return new ResponseEntity<>(savedBank, HttpStatus.CREATED);
		} catch (Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping("/getAll")
	public ResponseEntity<List<BankDetailMaster>> getAllBankDetails() {
		List<BankDetailMaster> list = bankService.getAllBankDetails();
		if (list.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NO_CONTENT);
		}
		return new ResponseEntity<>(list, HttpStatus.OK);
	}

	@PostMapping("/search")
	public ResponseEntity<List<BankDetailMaster>> searchBankDetails(@RequestBody BankDetailMaster req) {
		List<BankDetailMaster> list = bankService.searchBankDetails(req);
		if (list.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NO_CONTENT);
		}
		return new ResponseEntity<>(list, HttpStatus.OK);
	}

}
