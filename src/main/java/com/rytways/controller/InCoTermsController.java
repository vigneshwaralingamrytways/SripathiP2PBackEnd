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

import com.rytways.model.IncoTermsMaster;
import com.rytways.service.InCoTermsService;

@RequestMapping("/inCoTerms")
@RestController
public class InCoTermsController {

	@Autowired
	private InCoTermsService inCoTermsService;

	@PostMapping("/createInCoTerms")
	public ResponseEntity<IncoTermsMaster> createInCoTerms(@RequestBody IncoTermsMaster incoTermsMaster) {
		return new ResponseEntity<IncoTermsMaster>(inCoTermsService.createInCoTerms(incoTermsMaster), HttpStatus.OK);
	}

	@GetMapping("/getAll")
	public ResponseEntity<List<IncoTermsMaster>> loadIncoTerms() {
		return new ResponseEntity<List<IncoTermsMaster>>(inCoTermsService.getAll(), HttpStatus.OK);
	}

	@PostMapping("/searchInCo")
	public ResponseEntity<List<IncoTermsMaster>> searchGrnEntry(@RequestBody IncoTermsMaster incoTermsMaster) {

		String isSaved = "";

		List<IncoTermsMaster> searchInCo = inCoTermsService.searchInCo(incoTermsMaster);

		return new ResponseEntity<>(searchInCo, HttpStatus.OK);

	}
}
