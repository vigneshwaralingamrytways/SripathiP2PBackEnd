package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.UserProductCategoryMapping;
import com.rytways.service.UserProductCategoryMappingService;

@RestController
@RequestMapping("/userProductCategory")
public class UserProductCategoryMappingController {

	@Autowired
	private UserProductCategoryMappingService userProductCategoryMappingService;

	@PostMapping("/addNewUserProductCategory")
	public ResponseEntity<List<UserProductCategoryMapping>> addNewUserProductCategory(
			@RequestBody UserProductCategoryMapping userProductCategoryMapping) {
		return new ResponseEntity<List<UserProductCategoryMapping>>(
				userProductCategoryMappingService.addNewUserProductCategory(userProductCategoryMapping), HttpStatus.OK);
	}

	@PostMapping("/deleteUserProductCategory")
	public ResponseEntity<String> deleteUserProductCategory(
			@RequestBody UserProductCategoryMapping userProductCategoryMapping) {
		return new ResponseEntity<String>(
				userProductCategoryMappingService.deleteUserProductCategory(userProductCategoryMapping), HttpStatus.OK);
	}

	@PostMapping("/getAllUserProductCategoryMappingByUserId/{userId}")
	public ResponseEntity<List<UserProductCategoryMapping>> getAllUserProductCategoryMappingByUserId(
			@PathVariable Integer userId) {
		return new ResponseEntity<List<UserProductCategoryMapping>>(
				userProductCategoryMappingService.getAllUserProductCategoryMappingByUserId(userId), HttpStatus.OK);
	}
}
