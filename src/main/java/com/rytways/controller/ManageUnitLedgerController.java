package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ManageUnitLedger;
import com.rytways.service.ManageUnitLedgerService;

@RestController
@RequestMapping("/manageUnitLedger")
public class ManageUnitLedgerController {

	@Autowired
	private ManageUnitLedgerService service;

	@GetMapping("/getall")
	public ResponseEntity<List<ManageUnitLedger>> getAll() {
		List<ManageUnitLedger> list = service.getAll();
		return new ResponseEntity<>(list, HttpStatus.OK);
	}
	
	@PostMapping("/findByVoucherId/{voucherId}")
	public ResponseEntity<List<LoadOptionsDto>> findByVoucherId(@PathVariable Long voucherId) {
		List<LoadOptionsDto> list = service.findByVoucherId(voucherId);
		return new ResponseEntity<>(list, HttpStatus.OK);
	}

	@PostMapping("/create")
	public ResponseEntity<ManageUnitLedger> create(@RequestBody ManageUnitLedger data) {
		ManageUnitLedger savedData = service.Create(data);
		return new ResponseEntity<>(savedData, HttpStatus.CREATED);
	}

	@PutMapping("/update/{id}")
	public ResponseEntity<ManageUnitLedger> update(@PathVariable Long id, @RequestBody ManageUnitLedger data) {
		ManageUnitLedger updatedData = service.update(id, data);
		if (updatedData != null) {
			return new ResponseEntity<>(updatedData, HttpStatus.OK);
		}
		return new ResponseEntity<>(HttpStatus.NOT_FOUND);
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<String> delete(@PathVariable Long id) {
		String message = service.delete(id);
		if (message.contains("succus")) {
			return new ResponseEntity<>(message, HttpStatus.OK);
		}
		return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
	}
}
