package com.rytways.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.controller.RfqHdrController.RfqDetailIdsWrapper;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.dto.RfqPriceWorkingDto;
import com.rytways.model.CfsInvoiceHdr;
import com.rytways.model.ProformaInvoiceHdr;
import com.rytways.model.ProformaInvoiceHdrBackups;
import com.rytways.service.ProformaInvoiceHdrService;

@RestController
@RequestMapping("/proforma-invoice")
public class ProformaInvoiceHdrController {

	@Autowired
	private ProformaInvoiceHdrService proformaInvoiceHdrService;

	@PostMapping("/getBankDetails")
	public ResponseEntity<List<LoadOptionsDto>> getBankDetails() {
		return new ResponseEntity<List<LoadOptionsDto>>(proformaInvoiceHdrService.getBankDetails(), HttpStatus.OK);
	}

	@PostMapping("/getAllProformaInvoice")
	public ResponseEntity<List<ProformaInvoiceHdr>> getAllProformaInvoice() {
		return new ResponseEntity<List<ProformaInvoiceHdr>>(proformaInvoiceHdrService.getAllProformaInvoice(),
				HttpStatus.OK);
	}

	@PostMapping("/excelReport")
	public ResponseEntity<StreamingResponseBody> excelReport(@RequestBody ProformaInvoiceHdr proformaInvoiceHdr) {

		StreamingResponseBody responseBody = proformaInvoiceHdrService.writeExcel(proformaInvoiceHdr);

		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=ProformaInvoiceExcelReport.xlsx");

		return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_OCTET_STREAM).body(responseBody);
	}
//	@PostMapping("/findByProformaInvoiceHdrId/{proformaInvoiceHdrId}")
//	public ResponseEntity<ProformaInvoiceHdr> findByProformaInvoiceHdrId(@PathVariable Long proformaInvoiceHdrId){
//		return new ResponseEntity<ProformaInvoiceHdr>(proformaInvoiceHdrService.findByProformaInvoiceHdrId(proformaInvoiceHdrId),HttpStatus.OK);
//	}

	@PostMapping("/price-working")
	public List<RfqPriceWorkingDto> getPriceWorking(@RequestBody RfqDetailIdsWrapper wrapper) {

		return proformaInvoiceHdrService.getPriceWorkingData(wrapper.getRfqDetailIds());
	}

	@PostMapping("/findByProformaInvoiceHdrId/{proformaInvoiceHdrId}")
	public ResponseEntity<ProformaInvoiceHdr> findByProformaInvoiceHdrId(@PathVariable Long proformaInvoiceHdrId) {
		return new ResponseEntity<ProformaInvoiceHdr>(
				proformaInvoiceHdrService.findByProformaInvoiceHdrId(proformaInvoiceHdrId), HttpStatus.OK);
	}

	@PostMapping("/findByProformaInvoiceHdrIdBackups/{proformaInvoiceHdrId}")
	public ResponseEntity<ProformaInvoiceHdrBackups> findByProformaInvoiceHdrIdBackups(
			@PathVariable Long proformaInvoiceHdrId) {
		return new ResponseEntity<ProformaInvoiceHdrBackups>(
				proformaInvoiceHdrService.findByProformaInvoiceHdrIdBackups(proformaInvoiceHdrId), HttpStatus.OK);
	}

	@PostMapping("/create")
	public ResponseEntity<Map<String, Object>> createInvoice(@RequestBody ProformaInvoiceHdr proformaInvoiceHdr) {
		Map<String, Object> response = new HashMap<>();
		try {
			ProformaInvoiceHdr savedUser = proformaInvoiceHdrService.createProformaInvoice(proformaInvoiceHdr);
			response.put("status", 200);
			response.put("message", "SOC Created Successfully");
			response.put("data", savedUser);
			return ResponseEntity.ok(response);
		} catch (IllegalArgumentException e) {
			response.put("status", 400);
			response.put("message", e.getMessage());
			return ResponseEntity.badRequest().body(response);
		} catch (Exception e) {
			response.put("status", 500);
			response.put("message", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@PostMapping("/update")
	public ResponseEntity<Map<String, Object>> updateInvoice(@RequestBody ProformaInvoiceHdr proformaInvoiceHdr) {
		Map<String, Object> response = new HashMap<>();
		try {
			ProformaInvoiceHdr savedUser = proformaInvoiceHdrService.updateProformaInvoiceNew(proformaInvoiceHdr);
			response.put("status", 200);
			response.put("message", "SOC Updated Successfully");
			response.put("data", savedUser);
			return ResponseEntity.ok(response);
		} catch (IllegalArgumentException e) {
			response.put("status", 400);
			response.put("message", e.getMessage());
			return ResponseEntity.badRequest().body(response);
		} catch (Exception e) {
			response.put("status", 500);
			response.put("message", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@PostMapping("/cancel")
	public ResponseEntity<String> cancelRfq(@RequestBody ProformaInvoiceHdr proformaInvoiceHdr) {
		return new ResponseEntity<String>(proformaInvoiceHdrService.cancelProformaInvoice(proformaInvoiceHdr),
				HttpStatus.OK);
	}

	@PostMapping("/searchProformaInvoice")
	public ResponseEntity<List<ProformaInvoiceHdr>> searchRfq(@RequestBody ProformaInvoiceHdr proformaInvoiceHdr) {
		return new ResponseEntity<List<ProformaInvoiceHdr>>(
				proformaInvoiceHdrService.searchProformaInvoice(proformaInvoiceHdr), HttpStatus.OK);
	}

	@PostMapping("/loadProformaInvoiceDTO")
	public ResponseEntity<List<LoadOptionsDto>> loadProformaInvoiceDTO() {
		return new ResponseEntity<List<LoadOptionsDto>>(proformaInvoiceHdrService.loadProformaInvoiceDTO(),
				HttpStatus.OK);
	}

	// Cfs Invoice

	@PostMapping("/getAllCfsInvoice")
	public ResponseEntity<List<CfsInvoiceHdr>> getAllCfsInvoice() {
		return new ResponseEntity<List<CfsInvoiceHdr>>(proformaInvoiceHdrService.getAllCfsInvoice(), HttpStatus.OK);
	}

	@PostMapping("/generateCfsInvoice")
	public ResponseEntity<Map<String, Object>> generateCfsInvoice(@RequestBody CfsInvoiceHdr cfsInvoiceHdr) {
		Map<String, Object> response = new HashMap<>();
		try {
			CfsInvoiceHdr savedUser = proformaInvoiceHdrService.generateCfsInvoice(cfsInvoiceHdr);
			response.put("status", 200);
			response.put("message", "Cfs Invoice Created Successfully");
			response.put("data", savedUser);
			return ResponseEntity.ok(response);
		} catch (IllegalArgumentException e) {
			response.put("status", 400);
			response.put("message", e.getMessage());
			return ResponseEntity.badRequest().body(response);
		} catch (Exception e) {
			response.put("status", 500);
			response.put("message", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@PostMapping("/searchCfsInvoice")
	public ResponseEntity<List<CfsInvoiceHdr>> searchCfsInvoice(@RequestBody CfsInvoiceHdr cfsInvoiceHdr) {
		return new ResponseEntity<List<CfsInvoiceHdr>>(proformaInvoiceHdrService.searchCfsInvoice(cfsInvoiceHdr),
				HttpStatus.OK);
	}
}
