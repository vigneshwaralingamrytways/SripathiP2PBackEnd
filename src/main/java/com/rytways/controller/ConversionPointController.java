package com.rytways.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.repository.ConversionPointRepo;

@RestController
@RequestMapping("/conversionPoint")
public class ConversionPointController {

	@Autowired
	private ConversionPointRepo conversionPointRepo;

	@PostMapping("/loadOptions")
	public ResponseEntity<List<LoadOptionsStringDto>> loadOptions() {
		List<LoadOptionsStringDto> dto = conversionPointRepo.findAll().stream()
				.map(item -> new LoadOptionsStringDto(item.getConversionPoint(), item.getConversionPoint()))
				.collect(Collectors.toList());
		return new ResponseEntity<List<LoadOptionsStringDto>>(dto, HttpStatus.OK);
	}
}
