package com.rytways.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.Categories.ActiveStatus;
import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.repository.CompanyLocationRepo;
import com.rytways.repository.InvoiceCompanyRepo;

@RequestMapping("/invoice-company")
@RestController
public class InvoiceCompanyController {

	@Autowired
	private InvoiceCompanyRepo repo;

	@Autowired
	private CompanyLocationRepo companyLocationRepo;

	@GetMapping("/loadOptions")
	public ResponseEntity<List<LoadOptionIntegerDto>> loadsuppliersOptions() {

		List<LoadOptionIntegerDto> suppliers = repo.findByStatus(ActiveStatus.Yes).stream()
				.map(item -> new LoadOptionIntegerDto(item.getCompanyId(), item.getCompanyName()))
				.collect(Collectors.toList());

		return new ResponseEntity<>(suppliers, HttpStatus.OK);
	}

	@PostMapping("/getLocationByCompanyId/{companyId}")
	public ResponseEntity<List<LoadOptionsStringDto>> getLocationByCompanyId(@PathVariable int companyId) {

		List<LoadOptionsStringDto> suppliers = companyLocationRepo.findByCompanyId(companyId).stream()
				.map(item -> new LoadOptionsStringDto(item.getLocation(), item.getLocation()))
				.collect(Collectors.toList());
		return new ResponseEntity<>(suppliers, HttpStatus.OK);
	}

}
