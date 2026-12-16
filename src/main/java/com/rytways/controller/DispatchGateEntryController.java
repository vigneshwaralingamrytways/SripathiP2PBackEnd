package com.rytways.controller;

import java.io.FileNotFoundException;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.dto.BookedDispatchScreenDTO;
import com.rytways.model.DispatchGateEntry;
import com.rytways.model.InvoiceHdr;
import com.rytways.service.DispatchGateEntryService;

import net.sf.jasperreports.engine.JRException;

@RestController
@RequestMapping("/dispatchGateEntry")

public class DispatchGateEntryController {

	@Autowired
	private DispatchGateEntryService dispatchGateEntryService;

	@PostMapping("/saveGateEntry")
	public ResponseEntity<?> saveDispatchGateEntry(@RequestBody DispatchGateEntry entry) {
		try {
			DispatchGateEntry savedEntry = dispatchGateEntryService.saveDispatchGateEntry(entry);

			return ResponseEntity.ok(savedEntry);

		} catch (RuntimeException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.internalServerError().body(e.getMessage());

		}

	}

	@GetMapping("/getAll")
	public ResponseEntity<List<DispatchGateEntry>> getAllDispatchGateEntries() {
		return ResponseEntity.ok(dispatchGateEntryService.getAllDispatchGateEntry());
	}

	@PostMapping("/getFitness")
	public ResponseEntity<DispatchGateEntry> getFitness(@RequestBody DispatchGateEntry entry) {
		return ResponseEntity.ok(dispatchGateEntryService.getFitnessCheck(entry));

	}

	@PostMapping("/approveGatePass")
	public ResponseEntity<?> getPassApprove(@RequestBody DispatchGateEntry entry) {
		try {
			return ResponseEntity.ok(dispatchGateEntryService.getPassApprove(entry));
		} catch (RuntimeException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.internalServerError().body(e.getMessage());

		}
	}

	@PostMapping("/updateTime")
	public ResponseEntity<?> updateTime(@RequestBody DispatchGateEntry entry) {
		try {
			DispatchGateEntry savedEntry = dispatchGateEntryService.updateDateAndTime(entry);

			return ResponseEntity.ok(savedEntry);

		} catch (RuntimeException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.internalServerError().body(e.getMessage());

		}

	}

	@GetMapping("/getWeighment/{dispatchGateEntryId}")
	public ResponseEntity<?> getWeighment(@PathVariable Long dispatchGateEntryId) {
		try {
			return ResponseEntity.ok(dispatchGateEntryService.getWeighmentByGateEntryId(dispatchGateEntryId));
		} catch (RuntimeException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.internalServerError().body(e.getMessage());

		}

	}

	@PostMapping("/saveWeighment")
	public ResponseEntity<?> saveWeighment(@RequestBody Map<String, Object> req) {
		return ResponseEntity.ok(dispatchGateEntryService.saveWeighment(req));
	}

	@GetMapping("/getBookedDispatchScreenList/{vehicleBookingId}")
	public ResponseEntity<List<BookedDispatchScreenDTO>> getBookedDispatchScreenList(
			@PathVariable Long vehicleBookingId) {
		return ResponseEntity.ok(dispatchGateEntryService.getBookedDispatchScreenList(vehicleBookingId));
	}

	@PostMapping("/gatePassPdf/{vehicleBookingId}")
	public ResponseEntity<StreamingResponseBody> reportForInvoice(@PathVariable Long vehicleBookingId)
			throws JRException, FileNotFoundException {
		StreamingResponseBody responseBody = dispatchGateEntryService.generateGatePassPdf(vehicleBookingId);
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						"inline; filename=Document_Report_" + System.currentTimeMillis() + ".pdf")
				.contentType(MediaType.APPLICATION_PDF) // Better to specify PDF
				.body(responseBody);
	}

}