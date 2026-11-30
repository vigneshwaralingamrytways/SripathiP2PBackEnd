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

import com.rytways.model.PortOfLoading;
import com.rytways.service.PortOfLoadingService;

@RequestMapping("/portOfLoading")
@RestController
public class PortOfLoadingController {

	@Autowired
	private PortOfLoadingService portOfLoadingService;

	@PostMapping("/create")
	public ResponseEntity<PortOfLoading> create(@RequestBody PortOfLoading portOfLoading) {

		return new ResponseEntity<>(portOfLoadingService.create(portOfLoading), HttpStatus.OK);
	}

	@GetMapping("/getAll")
	public ResponseEntity<List<PortOfLoading>> getAllPortOfLoadings() {

		return new ResponseEntity<>(portOfLoadingService.getAllPortOfLoadings(), HttpStatus.OK);
	}

	@PostMapping("/searchPortOfLoading")
	public ResponseEntity<List<PortOfLoading>> searchPortOfLoading(@RequestBody PortOfLoading portOfLoading) {

		List<PortOfLoading> searchPortOfLoading = portOfLoadingService.searchPortOfLoading(portOfLoading);

		return new ResponseEntity<>(searchPortOfLoading, HttpStatus.OK);
	}
}