package com.rytways.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.dto.RequestDiscountDTO;
import com.rytways.dto.RequestDiscountDetailTransactionDTO;
import com.rytways.model.RequestDiscountDetail;
import com.rytways.model.RequestDiscountDetailTransaction;
import com.rytways.model.RequestDiscountHeader;
import com.rytways.repository.DispatchLocationGroupRepo;
import com.rytways.service.RequestDiscountHdrService;

@RequestMapping("/requestDiscountHdr")
@RestController
public class RequestDiscountHdrController {

	@Autowired
	private RequestDiscountHdrService service;

	@Autowired
	private DispatchLocationGroupRepo dispatchLocationGroupRepo;

	@PostMapping("/loadAllData")
	public ResponseEntity<List<RequestDiscountHeader>> loadAllData() {
		return new ResponseEntity<List<RequestDiscountHeader>>(service.loadAllData(), HttpStatus.OK);
	}

	@PostMapping("/loadData")
	public ResponseEntity<List<RequestDiscountHeader>> loadData() {
		return new ResponseEntity<List<RequestDiscountHeader>>(service.loadData(), HttpStatus.OK);
	}

	@PostMapping("/create")
	public ResponseEntity<RequestDiscountHeader> create(@RequestBody RequestDiscountHeader requestDiscountHeader) {
		return new ResponseEntity<RequestDiscountHeader>(service.create(requestDiscountHeader), HttpStatus.OK);
	}

	@PutMapping("/update")
	public ResponseEntity<RequestDiscountHeader> update(@RequestBody RequestDiscountHeader requestDiscountHeader) {
		return new ResponseEntity<RequestDiscountHeader>(service.update(requestDiscountHeader), HttpStatus.OK);
	}

	@PostMapping("/searchForAllDiscounts")
	public ResponseEntity<List<RequestDiscountHeader>> searchForAllDiscounts(@RequestBody RequestDiscountHeader hdr) {
		return new ResponseEntity<List<RequestDiscountHeader>>(service.searchForAllDiscounts(hdr), HttpStatus.OK);
	}

	@PostMapping("/search")
	public ResponseEntity<List<RequestDiscountHeader>> search(@RequestBody RequestDiscountHeader hdr) {
		return new ResponseEntity<List<RequestDiscountHeader>>(service.search(hdr), HttpStatus.OK);
	}

	@PostMapping("/loadReqDiscountStatus")
	public ResponseEntity<List<LoadOptionsDto>> loadReqDiscountStatus() {
		return new ResponseEntity<List<LoadOptionsDto>>(service.loadReqDiscountStatus(), HttpStatus.OK);
	}

	@PostMapping("/loadReqDiscountApprovalStatus")
	public ResponseEntity<List<LoadOptionsDto>> loadReqDiscountApprovalStatus() {
		return new ResponseEntity<List<LoadOptionsDto>>(service.loadReqDiscountApprovalStatus(), HttpStatus.OK);
	}

	@PostMapping("/getAvailableDiscountForDealer/{dealerDirectCustomer}")
	public ResponseEntity<List<RequestDiscountHeader>> getAvailableDiscountForDealer(
			@PathVariable Long dealerDirectCustomer) {

		return new ResponseEntity<List<RequestDiscountHeader>>(
				service.getAvailableDiscountForDealer(dealerDirectCustomer), HttpStatus.OK);
	}

	@PostMapping("/updateStatus/{requestDiscountId}")
	public ResponseEntity<RequestDiscountHeader> updateStatus(@PathVariable Long requestDiscountId) {
		return new ResponseEntity<RequestDiscountHeader>(service.updateStatus(requestDiscountId), HttpStatus.OK);
	}

	@PostMapping("/publishDiscount")
	public ResponseEntity<RequestDiscountHeader> publishDiscount(@RequestBody RequestDiscountHeader hdr) {
		return new ResponseEntity<RequestDiscountHeader>(service.publishDiscount(hdr), HttpStatus.OK);
	}
	
	@PostMapping("/cancelDiscount")
	public ResponseEntity<String> cancelDiscount(@RequestBody RequestDiscountHeader hdr) {
		return new ResponseEntity<String>(service.cancelDiscount(hdr), HttpStatus.OK);
	}

	@PostMapping("/getDiscountAndPriceValid/{customerId}")
	public ResponseEntity<Map<String, Object>> getDiscountAndPriceValid(@PathVariable Long customerId) {

		Map<String, Object> response = new HashMap<>();
		try {
			String savedUser = service.getDiscountAndPriceValid(customerId);
			response.put("status", 200);
			response.put("message", savedUser);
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
	
	//------------------------------------------------------------------------------------------

	@PostMapping("/getReqDiscountHistory/{requestDiscountId}")
	public ResponseEntity<List<RequestDiscountDetailTransaction>> getReqDiscountHistory(
			@PathVariable Long requestDiscountId) {
		return new ResponseEntity<List<RequestDiscountDetailTransaction>>(
				service.getReqDiscountHistory(requestDiscountId), HttpStatus.OK);
	}

	@PostMapping("/getAllReqDiscountHistoryByRequestDiscountId/{requestDiscountId}")
	public ResponseEntity<List<RequestDiscountDetailTransaction>> getAllReqDiscountHistoryByRequestDiscountId(
			@PathVariable Long requestDiscountId) {
		return new ResponseEntity<List<RequestDiscountDetailTransaction>>(
				service.getAllReqDiscountHistoryByRequestDiscountId(requestDiscountId), HttpStatus.OK);
	}

	@PostMapping("/getAllReqDiscountHistoryForDiscountApproval")
	public ResponseEntity<List<RequestDiscountDetailTransactionDTO>> getAllReqDiscountHistoryForDiscountApprovalByRequestDiscountId(
			@RequestBody RequestDiscountDTO requestDiscountDTO) {
		return new ResponseEntity<List<RequestDiscountDetailTransactionDTO>>(
				service.getAllReqDiscountHistoryForDiscountApprovalByRequestDiscountId(
						requestDiscountDTO.getRequestDiscountDetail(),
						requestDiscountDTO.getRequestDiscountDetailTransaction()),
				HttpStatus.OK);
	}

	@PostMapping("/getAllReqDiscountHistoryForDiscountApprovalByRequestDiscountId/{requestDiscountId}")
	public ResponseEntity<List<RequestDiscountDetailTransactionDTO>> getAllReqDiscountHistoryForDiscountApprovalByRequestDiscountId(
			@PathVariable Long requestDiscountId) {
		return new ResponseEntity<List<RequestDiscountDetailTransactionDTO>>(
				service.getAllReqDiscountHistoryForDiscountApprovalByRequestDiscountId(requestDiscountId),
				HttpStatus.OK);
	}
	//------------------------------------------------------------------------------------------

	@PostMapping("/excelReport")
	public ResponseEntity<StreamingResponseBody> excelReport(@RequestBody RequestDiscountHeader reqHdr) {
		StreamingResponseBody responseBody = service.writeExcel(reqHdr);

		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename= Discount List.xlsx");

		return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_OCTET_STREAM).body(responseBody);
	}

	// -----------------------------Added
	// new------------------------------------------------------
	@PostMapping("/getDiscountByCustomers")
	public ResponseEntity<List<RequestDiscountDetail>> getDiscountByCustomers(@RequestBody RequestDiscountHeader hdr) {
		return new ResponseEntity<List<RequestDiscountDetail>>(service.getDiscountByCustomers(hdr), HttpStatus.OK);
	}

	@PostMapping("/getDispatchLocations")
	public ResponseEntity<List<LoadOptionsDto>> getDispatchLocations() {
		List<LoadOptionsDto> dto = dispatchLocationGroupRepo.findAll().stream()
				.map(item -> new LoadOptionsDto(item.getId(), item.getGroupName())).collect(Collectors.toList());
		return new ResponseEntity<List<LoadOptionsDto>>(dto, HttpStatus.OK);
	}
}
