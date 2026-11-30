package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.service.RequestDiscountBasisService;

@RestController
@RequestMapping("/requestDiscountBasis")
public class RequestDiscountBasisController {

	 @Autowired
	 private RequestDiscountBasisService requestDiscountBasisService;
	 
	 @PostMapping("/loadDTO")
	 public ResponseEntity<List<LoadOptionsDto>> loadDTO(){
		 return new ResponseEntity<List<LoadOptionsDto>>(requestDiscountBasisService.loadDTO(),HttpStatus.OK);
	 }
}
