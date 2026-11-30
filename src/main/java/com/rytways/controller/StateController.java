package com.rytways.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.repository.StateRepository;

@RestController
@RequestMapping("/state")
public class StateController {

	@Autowired
	private StateRepository stateRepo;

	@GetMapping("/loadOptions")
	public ResponseEntity<List<LoadOptionIntegerDto>> loadMaterialsOptions() {
		List<LoadOptionIntegerDto> states = stateRepo.findLoadOptions();
		return new ResponseEntity<>(states, HttpStatus.OK);
	}

	@PostMapping("/loadOptionsDto")
	public ResponseEntity<List<LoadOptionsStringDto>> loadOptionsDto() {
		List<LoadOptionsStringDto> states = stateRepo.findAll().stream()
				.map(item -> new LoadOptionsStringDto(item.getStateName(), item.getStateName()))
				.collect(Collectors.toList());
		return new ResponseEntity<>(states, HttpStatus.OK);
	}

}