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

import com.rytways.dto.LoadOptionsDto;
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.dto.RfqPriceWorkingDto;
import com.rytways.model.RfqHdr;
import com.rytways.model.RfqHdrBackups;
import com.rytways.service.RfqService;

import lombok.Getter;
import lombok.Setter;

@RestController
@RequestMapping("/rfq")
public class RfqHdrController {

	@Autowired
	private RfqService rfqService;

	@Getter
	@Setter
	public static class RfqDetailIdsWrapper {
		private List<Long> rfqDetailIds;
	}

	@PostMapping("/loadIncoTerms")
	public ResponseEntity<List<LoadOptionsStringDto>> loadIncoTerms() {
		return new ResponseEntity<List<LoadOptionsStringDto>>(rfqService.loadIncoTerms(), HttpStatus.OK);
	}

	@PostMapping("/loadPortOfLoading")
	public ResponseEntity<List<LoadOptionsStringDto>> loadPortOfLoading() {
		return new ResponseEntity<List<LoadOptionsStringDto>>(rfqService.loadPortOfLoading(), HttpStatus.OK);
	}

	@PostMapping("/loadPortOfDischarge")
	public ResponseEntity<List<LoadOptionsStringDto>> loadPortOfDischarge() {
		return new ResponseEntity<List<LoadOptionsStringDto>>(rfqService.loadPortOfDischarge(), HttpStatus.OK);
	}

	@PostMapping("/loadModeOfPackaging")
	public ResponseEntity<List<LoadOptionsStringDto>> loadModeOfPackaging() {
		return new ResponseEntity<List<LoadOptionsStringDto>>(rfqService.loadModeOfPackaging(), HttpStatus.OK);
	}

	@PostMapping("/getAllRfq")
	public ResponseEntity<List<RfqHdr>> getAllRfq() {
		return new ResponseEntity<List<RfqHdr>>(rfqService.getAllRfq(), HttpStatus.OK);
	}

	@PostMapping("/rfqExcelReport")
	public ResponseEntity<StreamingResponseBody> rfqExcelReport(@RequestBody RfqHdr rfqHdr) {

		StreamingResponseBody responseBody = rfqService.writeRfqExcel(rfqHdr);

		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=EPA Register Excel Report.xlsx");

		return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_OCTET_STREAM).body(responseBody);
	}

	@PostMapping("/findByRfqHdrId/{rfqHdrId}")
	public ResponseEntity<RfqHdr> findByRfqHdrId(@PathVariable Long rfqHdrId) {
		return new ResponseEntity<RfqHdr>(rfqService.getRfqById(rfqHdrId), HttpStatus.OK);
	}

	@PostMapping("/getRfqHdrHistory/{rfqHdrId}")
	public ResponseEntity<RfqHdrBackups> findByRfqHdrIdRfqHdrHistory(@PathVariable Long rfqHdrId) {
		return new ResponseEntity<RfqHdrBackups>(rfqService.getRfqHdrHistory(rfqHdrId), HttpStatus.OK);
	}

	@PostMapping("/getAllExportInvoiceStatus")
	public ResponseEntity<List<LoadOptionsDto>> getAllExportInvoiceStatus() {
		return new ResponseEntity<List<LoadOptionsDto>>(rfqService.getAllExportInvoiceStatus(), HttpStatus.OK);
	}

	@PostMapping("/price-working")
	public List<RfqPriceWorkingDto> getPriceWorking(@RequestBody RfqDetailIdsWrapper wrapper) {

		return rfqService.getPriceWorkingData(wrapper.getRfqDetailIds());
	}

	@PostMapping("/price-working-Backups")
	public List<RfqPriceWorkingDto> getPriceWorkingDataFromBackup(@RequestBody RfqDetailIdsWrapper wrapper) {

		return rfqService.getPriceWorkingDataFromBackup(wrapper.getRfqDetailIds());
	}

	@PostMapping("/create")
	public ResponseEntity<Map<String, Object>> createInvoice(@RequestBody RfqHdr rfqHdr) {
		Map<String, Object> response = new HashMap<>();
		try {
			RfqHdr savedUser = rfqService.createRfq(rfqHdr);
			response.put("status", 200);
			response.put("message", "Price Approval Request Created Successfully");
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
	public ResponseEntity<Map<String, Object>> updateInvoice(@RequestBody RfqHdr rfqHdr) {
		Map<String, Object> response = new HashMap<>();
		try {
			RfqHdr savedUser = rfqService.updateRfqNew(rfqHdr);

//			RfqHdr savedUser = rfqService.updateRfq(rfqHdr);
			response.put("status", 200);
			response.put("message", "Price Approval Request Updated Successfully");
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
	public ResponseEntity<String> cancelRfq(@RequestBody RfqHdr rfqHdr) {
		return new ResponseEntity<String>(rfqService.cancelRfq(rfqHdr), HttpStatus.OK);
	}

	@PostMapping("/searchRfq")
	public ResponseEntity<List<RfqHdr>> searchRfq(@RequestBody RfqHdr rfqHdr) {
		return new ResponseEntity<List<RfqHdr>>(rfqService.searchRfq(rfqHdr), HttpStatus.OK);
	}

	@PostMapping("/loadRfqDTO")
	public ResponseEntity<List<LoadOptionsDto>> loadRfqDTO() {
		return new ResponseEntity<List<LoadOptionsDto>>(rfqService.loadRfqDTO(), HttpStatus.OK);
	}
}
