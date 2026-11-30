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

import com.rytways.dto.SalesInvoiceReportByCustomerDTO;
import com.rytways.dto.SalesInvoiceReportDTO;
import com.rytways.model.SalesInvoiceReport;
import com.rytways.service.SalesInvoiceDispatchReportTrackingService;

@RequestMapping("/salesInvoiceDispatchReport")
@RestController
public class SalesInvoiceDispatchReportTrackingController {

	@Autowired
	private SalesInvoiceDispatchReportTrackingService salesInvoiceDispatchReportTrackingService;

	@PostMapping("/getLastMonthData")
	private ResponseEntity<List<SalesInvoiceReportDTO>> getLastMonthData() {
		return new ResponseEntity<List<SalesInvoiceReportDTO>>(
				salesInvoiceDispatchReportTrackingService.getLastMonthData(), HttpStatus.OK);
	}

	@PostMapping("/getLastMonthDataByUnitAndCustomerWise/{unit}")
	private ResponseEntity<List<SalesInvoiceReportByCustomerDTO>> getLastMonthDataByUnitAndCustomerWise(
			@PathVariable String unit) {
		return new ResponseEntity<List<SalesInvoiceReportByCustomerDTO>>(
				salesInvoiceDispatchReportTrackingService.getLastMonthDataByUnitAndCustomerWise(unit), HttpStatus.OK);
	}

	@PostMapping("/searchInvoiceDispatchReport")
	private ResponseEntity<List<SalesInvoiceReportDTO>> searchInvoiceDispatchReport(
			@RequestBody SalesInvoiceReport salesInvoiceReport) {
		return new ResponseEntity<List<SalesInvoiceReportDTO>>(
				salesInvoiceDispatchReportTrackingService.searchInvoiceDispatchReport(salesInvoiceReport),
				HttpStatus.OK);
	}

	@PostMapping("/searchInvoiceDispatchReportByCustomer")
	private ResponseEntity<List<SalesInvoiceReportByCustomerDTO>> searchInvoiceDispatchReportByCustomer(
			@RequestBody SalesInvoiceReport salesInvoiceReport) {
		return new ResponseEntity<List<SalesInvoiceReportByCustomerDTO>>(
				salesInvoiceDispatchReportTrackingService.searchInvoiceDispatchReportByCustomer(salesInvoiceReport),
				HttpStatus.OK);
	}
}
