package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.HsCode;
import com.rytways.service.HsCodeService;

@RestController
@RequestMapping("/hsCode")
public class HsCodeController {

	@Autowired
	private HsCodeService hsCodeService;

	@PostMapping("/create")
	public ResponseEntity<HsCode> createHsCode(@RequestBody HsCode hsCode) {
		return new ResponseEntity<HsCode>(hsCodeService.createHsCode(hsCode), HttpStatus.OK);
	}

	@PostMapping("/getAllHsCode")
	public ResponseEntity<List<HsCode>> getAllHsCode() {
		return new ResponseEntity<List<HsCode>>(hsCodeService.getAllHsCode(), HttpStatus.OK);
	}
}
