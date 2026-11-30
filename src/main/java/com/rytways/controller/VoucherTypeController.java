package com.rytways.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.VoucherType;
import com.rytways.repository.VoucherTypeRepo;

@RestController
@RequestMapping("/voucherType")
public class VoucherTypeController {

	@Autowired
	private VoucherTypeRepo voucherTypeRepo;
	
	@PostMapping("/create")
	public ResponseEntity<VoucherType> create(@RequestBody VoucherType type){
		return new ResponseEntity<VoucherType>(voucherTypeRepo.save(type),HttpStatus.OK);
	}
	
	@PostMapping("/loadInititalData")
	public ResponseEntity<List<VoucherType>> loadInititalData(){
		return new ResponseEntity<List<VoucherType>>(voucherTypeRepo.findAll(),HttpStatus.OK);
	}
	
	@PostMapping("/findByUnit/{unit}")
	public ResponseEntity<List<LoadOptionsDto>> findByUnit(@PathVariable String unit){
		return new ResponseEntity<List<LoadOptionsDto>>(
				voucherTypeRepo.findByUnit(unit)
				.stream()
				.map(item->new LoadOptionsDto(item.getId(), item.getVoucherType()))
				.collect(Collectors.toList()),
				HttpStatus.OK);
	}
}
