package com.rytways.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

import com.rytways.dto.ConsolidatedDc;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.DeliveryNoteDetail;
import com.rytways.model.DeliveryNoteHdr;
import com.rytways.service.DeliveryNoteHdrService;

@RestController
@RequestMapping("/delivery-note")
public class DeliveryNoteHdrController {

	private DeliveryNoteHdrService deliveryNoteHdrService;

	public DeliveryNoteHdrController(DeliveryNoteHdrService deliveryNoteHdrService) {
		this.deliveryNoteHdrService = deliveryNoteHdrService;
	}

	@PostMapping("/getConsolidatedDeliveryNote")
	public ResponseEntity<List<ConsolidatedDc>> getConsolidatedDeliveryNote() {
		return new ResponseEntity<List<ConsolidatedDc>>(deliveryNoteHdrService.getConsolidatedDeliveryNote(),
				HttpStatus.OK);
	}

	@PostMapping("/getAllDeliveryNote")
	public ResponseEntity<List<DeliveryNoteHdr>> getAllDeliveryNote() {
		return new ResponseEntity<List<DeliveryNoteHdr>>(deliveryNoteHdrService.getAllDeliveryNote(), HttpStatus.OK);
	}

	@PostMapping("/findByDeliveryNoteHdrId/{deliveryNoteHdrId}")
	public ResponseEntity<DeliveryNoteHdr> findByDeliveryNoteHdrId(@PathVariable Long deliveryNoteHdrId) {
		return new ResponseEntity<DeliveryNoteHdr>(deliveryNoteHdrService.findByDeliveryNoteHdrId(deliveryNoteHdrId),
				HttpStatus.OK);
	}

	@PostMapping("/findByProformaInvoiceHdrId/{proformaInvoiceHdrId}")
	public ResponseEntity<List<DeliveryNoteDetail>> findByProformaInvoiceHdrId(
			@PathVariable Long proformaInvoiceHdrId) {
		return new ResponseEntity<List<DeliveryNoteDetail>>(
				deliveryNoteHdrService.findByProformaInvoiceHdrId(proformaInvoiceHdrId), HttpStatus.OK);
	}

	@PostMapping("/searchConsolidatedDeliveryNote")
	public List<ConsolidatedDc> searchConsolidatedDeliveryNote(@RequestBody DeliveryNoteHdr hdr) {
		return deliveryNoteHdrService.searchConsolidatedDeliveryNote(hdr);
	}

	@PostMapping("/create")
	public ResponseEntity<Map<String, Object>> createDeliveryNote(@RequestBody DeliveryNoteHdr deliveryNoteHdr) {
		Map<String, Object> response = new HashMap<>();
		try {
			DeliveryNoteHdr savedUser = deliveryNoteHdrService.createDeliveryNote(deliveryNoteHdr);
			response.put("status", 200);
			response.put("message", "Delivery Note Created Successfully");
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
	public ResponseEntity<Map<String, Object>> updateDeliveryNote(@RequestBody DeliveryNoteHdr deliveryNoteHdr) {
		Map<String, Object> response = new HashMap<>();
		try {
			DeliveryNoteHdr savedUser = deliveryNoteHdrService.updateDeliveryNote(deliveryNoteHdr);
			response.put("status", 200);
			response.put("message", "Delivery Note Updated Successfully");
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
	public ResponseEntity<String> cancelDeliveryNote(@RequestBody DeliveryNoteHdr deliveryNoteHdr) {
		return new ResponseEntity<String>(deliveryNoteHdrService.cancelDeliveryNote(deliveryNoteHdr), HttpStatus.OK);
	}

	@PostMapping("/searchDeliveryNote")
	public ResponseEntity<List<DeliveryNoteHdr>> searchRfq(@RequestBody DeliveryNoteHdr deliveryNoteHdr) {
		return new ResponseEntity<List<DeliveryNoteHdr>>(deliveryNoteHdrService.searchDeliveryNote(deliveryNoteHdr),
				HttpStatus.OK);
	}

	@PostMapping("/loadDeliveryNoteDTO")
	public ResponseEntity<List<LoadOptionsDto>> loadDeliveryNoteDTO() {
		return new ResponseEntity<List<LoadOptionsDto>>(deliveryNoteHdrService.loadDeliveryNoteDTO(), HttpStatus.OK);
	}

	@PostMapping("/loadOrderNoDTO/{proformaInvoiceHdrId}")
	public ResponseEntity<List<LoadOptionsDto>> loadOrderNoDTO(@PathVariable Long proformaInvoiceHdrId) {
		return new ResponseEntity<List<LoadOptionsDto>>(deliveryNoteHdrService.loadOrderNoDTO(proformaInvoiceHdrId),
				HttpStatus.OK);
	}
	@PostMapping("/deliveryNoteExcelReport")
	public ResponseEntity<StreamingResponseBody> deliveryNoteExcelReport(@RequestBody DeliveryNoteHdr deliveryNoteHdr) {
	    StreamingResponseBody responseBody = deliveryNoteHdrService.writeDeliveryNoteExcel(deliveryNoteHdr);

	    HttpHeaders headers = new HttpHeaders();
	    headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename = Delivery Note Excel Report.xlsx");

	    return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_OCTET_STREAM).body(responseBody);
	}

}
