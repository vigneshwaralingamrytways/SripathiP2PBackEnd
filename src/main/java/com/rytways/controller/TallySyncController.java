package com.rytways.controller;

 
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.mssql4.model.TallyUnitEntity;
import com.rytways.service.TallySyncService;

@RestController
@RequestMapping("/orderInvoice")
public class TallySyncController {

	@Autowired
	private TallySyncService tallySyncService;

	@GetMapping("/testTally")
	public List<TallyUnitEntity> getAll() {
		return tallySyncService.getTest();
	}

	@PostMapping("/sendTally")
	public ResponseEntity<?> sendInvoicesToTally(@RequestBody List<Long> selectedInvoiceIds) {
		try {
			if (selectedInvoiceIds == null || selectedInvoiceIds.isEmpty()) {
				return ResponseEntity.badRequest().body("Please select at least one invoice.");
			}

			tallySyncService.syncInvoicesToTallyConnect(selectedInvoiceIds);

			return ResponseEntity.ok("Invoices successfully synced to Tally Connect DB!");
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(500).body("Sync failed: " + e.getMessage());
		}
	}
}