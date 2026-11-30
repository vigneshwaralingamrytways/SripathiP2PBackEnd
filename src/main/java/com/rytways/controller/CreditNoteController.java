package com.rytways.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.service.ConsolidatedInvoiceService;

@RestController
@RequestMapping("/credit-note")
public class CreditNoteController {

	@Autowired
	private ConsolidatedInvoiceService service;

	@PostMapping("/generate-staging")
	public String generateStaging(@RequestParam String startDate, @RequestParam String endDate) {

		service.generateStagingData(LocalDate.parse(startDate), LocalDate.parse(endDate));

		return "Staging data generated successfully";
	}

	@PostMapping("/generate-monthly-creditNote")
	public String generateMonthlyCreditNote(@RequestParam int month, @RequestParam int year) {

		service.generateMonthlyCreditNote(month, year);

		return "Monthly Credit Note Generated Successfully";
	}

}