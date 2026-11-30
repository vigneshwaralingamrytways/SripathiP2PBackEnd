package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.CustomerSummaryDto;
import com.rytways.dto.GsmWiseDetailsDTO;
import com.rytways.dto.ProductDetailsDTO;
import com.rytways.dto.RegionDetailsDTO;
import com.rytways.dto.SheetDashBoardSearchDTO;
import com.rytways.dto.SizeWiseDetailsDTO;
import com.rytways.dto.UnitWiseDetailsDTO;
import com.rytways.service.ReportAnalysisService;

@RestController
@RequestMapping("/reportAnalysis")
public class ReportAnalysisController {

	@Autowired
	private ReportAnalysisService service;

	// --------------------------------CUSTOMER
	// ANALYSIS-----------------------------------

	@PostMapping("/loadCustomerWise")
	public ResponseEntity<List<CustomerSummaryDto>> getCustomerWiseData(@RequestBody UnitWiseDetailsDTO dto) {
		return new ResponseEntity<List<CustomerSummaryDto>>(service.getCustomerSummaries(dto), HttpStatus.OK);
	}

	@PostMapping("/loadCustomerAndProductWise")
	public ResponseEntity<List<ProductDetailsDTO>> loadCustomerAndProductWise(@RequestBody CustomerSummaryDto dto) {
		return new ResponseEntity<List<ProductDetailsDTO>>(service.loadCustomerAndProductWise(dto.getUnit(),
				dto.getFromDate(), dto.getToDate(), dto.getCustomerName(), dto.getRegion()), HttpStatus.OK);
	}

	@PostMapping("/loadCustomerAndProductAndGsmWise")
	public ResponseEntity<List<GsmWiseDetailsDTO>> loadCustomerAndProductAndGsmWise(
			@RequestBody ProductDetailsDTO dto) {
		return new ResponseEntity<List<GsmWiseDetailsDTO>>(service.loadCustomerAndProductAndGsmWise(dto.getUnit(),
				dto.getFromDate(), dto.getToDate(), dto.getCustomerName(), dto.getProduct(), dto.getRegion()),
				HttpStatus.OK);
	}

	@PostMapping("/loadCustomerAndProductAndGsmAndSizeWise")
	public ResponseEntity<List<SizeWiseDetailsDTO>> loadCustomerAndProductAndGsmAndSizeWise(
			@RequestBody GsmWiseDetailsDTO dto) {
		return new ResponseEntity<List<SizeWiseDetailsDTO>>(
				service.loadCustomerAndProductAndGsmAndSizeWise(dto.getUnit(), dto.getFromDate(), dto.getToDate(),
						dto.getCustomerName(), dto.getProduct(), dto.getGsm()),
				HttpStatus.OK);
	}

	// --------------------------PRODUCT SALES ANALYSIS------------------------

	@PostMapping("/loadUnitWise")
	public ResponseEntity<List<UnitWiseDetailsDTO>> loadUnitWise(@RequestBody SheetDashBoardSearchDTO dto) {
		return new ResponseEntity<List<UnitWiseDetailsDTO>>(service.loadUnitWise(dto), HttpStatus.OK);
	}

	// --------------------------Region SALES ANALYSIS------------------------

	@PostMapping("/loadRegionWise")
	public ResponseEntity<List<RegionDetailsDTO>> loadRegionWise(@RequestBody SheetDashBoardSearchDTO dto) {
		return new ResponseEntity<List<RegionDetailsDTO>>(service.loadRegionWise(dto), HttpStatus.OK);
	}
}
