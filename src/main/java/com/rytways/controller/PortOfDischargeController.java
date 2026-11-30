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

import com.rytways.model.PortOfDischarge;
import com.rytways.service.PortOfDischargeService;

@RequestMapping("/portOfDischarge")
@RestController
public class PortOfDischargeController {

	@Autowired
	private PortOfDischargeService portOfDischargeService;

	@PostMapping("/create")
	public ResponseEntity<PortOfDischarge> create(@RequestBody PortOfDischarge portOfDischarge) {

		return new ResponseEntity<>(portOfDischargeService.create(portOfDischarge), HttpStatus.OK);
	}

	@GetMapping("/getAll")
	public ResponseEntity<List<PortOfDischarge>> getAllPortOfDischarge() {

		return new ResponseEntity<>(portOfDischargeService.getAllPortOfDischarge(), HttpStatus.OK);
	}

	@PostMapping("/searchPortOfDischarge")
	public ResponseEntity<List<PortOfDischarge>> searchPortOfDischarge(@RequestBody PortOfDischarge portOfDischarge) {

		List<PortOfDischarge> searchPortOfDischarge = portOfDischargeService.searchPortOfDischarge(portOfDischarge);

		return new ResponseEntity<>(searchPortOfDischarge, HttpStatus.OK);
	}
}