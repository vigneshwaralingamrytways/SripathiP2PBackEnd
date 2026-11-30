package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.ItemMasterDTO;
import com.rytways.model.ProductSync;
import com.rytways.service.TokenService;

@RestController
@RequestMapping("api/sripathi")
public class TokenController {
	@Autowired
	private TokenService tokenService;

	@GetMapping("/getItemMaster")
	public ResponseEntity<?> getItemMasterForTally(@RequestParam("maxId") Long maxId,
			@RequestParam("ids") List<Long> ids) {
		try {
			List<ItemMasterDTO> returnData = tokenService.getItemMasterForTally(maxId, ids);
			return new ResponseEntity<>(returnData, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping("/createSyncedData")
	public ResponseEntity<String> createSyncedData(@RequestBody List<ProductSync> NewProductSync) {
		try {
			String returnData = tokenService.createProductSync(NewProductSync);
			return new ResponseEntity<>(returnData, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
}
