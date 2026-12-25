package com.rytways.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

import com.rytways.model.DispatchOrderDetails;
import com.rytways.model.ScanBundles;
import com.rytways.service.ScanBundlesService;

@RestController
@RequestMapping("/scanBundles")
public class ScanBundlesController {

	@Autowired
	private ScanBundlesService scanBundlesService;

	@GetMapping("/getAll")
	public ResponseEntity<List<ScanBundles>> getAll() {
		return ResponseEntity.ok(scanBundlesService.getAllScanBundles());
	}

	@DeleteMapping("/deleteScanBundle/{id}")
	public ResponseEntity<?> deleteScanBundle(@PathVariable("id") Long id) {
		Map<String, Object> response = new HashMap<>();
		try {
			scanBundlesService.deleteScanBundle(id);
			response.put("status", "success");
			response.put("message", "Scan bundle deleted successfully");
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			response.put("status", "error");
			response.put("message", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@PostMapping("/saveLoaded")
	public ResponseEntity<DispatchOrderDetails> saveLoaded(@RequestBody ScanBundles scanBundle) {
		DispatchOrderDetails saved = scanBundlesService.saveLoaded(scanBundle);
		return new ResponseEntity<>(saved, HttpStatus.CREATED);
	}

	@GetMapping("/findByScanBundleId/{id}")
	public ResponseEntity<ScanBundles> getById(@PathVariable Long id) {
		return scanBundlesService.getScanBundleById(id).map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@GetMapping("/findBydispatchOrderDetailsId/{dispatchOrderDetailsId}")
	public ResponseEntity<List<ScanBundles>> findBydispatchOrderDetailsId(@PathVariable Long dispatchOrderDetailsId) {

		return ResponseEntity.ok(scanBundlesService.findBydispatchOrderDetailsId(dispatchOrderDetailsId));
	}

	@PostMapping("/createScanBundle")
	public ResponseEntity<ScanBundles> create(@RequestBody ScanBundles scanBundle) {
		ScanBundles saved = scanBundlesService.createScanBundle(scanBundle);
		return new ResponseEntity<>(saved, HttpStatus.CREATED);
	}

	@PostMapping("/bulkCreateScanBundles")
	public ResponseEntity<List<ScanBundles>> createBulk(@RequestBody List<ScanBundles> scanBundles) {
		List<ScanBundles> savedList = scanBundlesService.createScanBundlesBulk(scanBundles);
		return new ResponseEntity<>(savedList, HttpStatus.CREATED);
	}

	@PostMapping("/bulkScanUpdate")
	public ResponseEntity<List<ScanBundles>> bulkScanUpdate(@RequestBody ScanBundles scanBundles) {
		List<ScanBundles> savedList = scanBundlesService.bulkUpdate(scanBundles);
		return new ResponseEntity<>(savedList, HttpStatus.CREATED);
	}

	@PutMapping("/updateBundle/{id}")
	public ResponseEntity<ScanBundles> update(@PathVariable Long id, @RequestBody ScanBundles scanBundle) {
		ScanBundles updated = scanBundlesService.updateScanBundle(id, scanBundle);
		return ResponseEntity.ok(updated);
	}

}