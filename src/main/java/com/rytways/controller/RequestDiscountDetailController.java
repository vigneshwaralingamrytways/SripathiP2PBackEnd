package com.rytways.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.RequestDiscountDetail;
import com.rytways.service.RequestDiscountDetailService;

@RestController
@RequestMapping("/requestDiscountDetail")
public class RequestDiscountDetailController {

	@Autowired
	private RequestDiscountDetailService requestDiscountDetailService;

	@PostMapping("/getDiscountDetailByRequestDiscountId/{requestDiscountId}")
	public ResponseEntity<List<RequestDiscountDetail>> getDiscountDetail(@PathVariable Long requestDiscountId) {
		return new ResponseEntity<List<RequestDiscountDetail>>(
				requestDiscountDetailService.getDiscountDetail(requestDiscountId), HttpStatus.OK);
	}

	@PostMapping("/create")
	public ResponseEntity<?> create(@RequestBody RequestDiscountDetail requestDiscountDetail) {
		try {
			RequestDiscountDetail saved = requestDiscountDetailService.create(requestDiscountDetail);
	        return ResponseEntity.ok(saved);
		} catch (Exception e) {
			Map<String, String> error = new HashMap<String, String>();
			error.put("message", e.getMessage());
			return ResponseEntity.badRequest().body(error);
		}
	}

	@PutMapping("/update")
	public ResponseEntity<?> update(@RequestBody RequestDiscountDetail requestDiscountDetail) {
		try {
			RequestDiscountDetail saved = requestDiscountDetailService.update(requestDiscountDetail);
	        return ResponseEntity.ok(saved);
		} catch (Exception e) {
			Map<String, String> error = new HashMap<String, String>();
			error.put("message", e.getMessage());
			return ResponseEntity.badRequest().body(error);
		}
		
	}
}
