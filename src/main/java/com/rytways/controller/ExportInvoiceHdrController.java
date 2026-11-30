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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.dto.ContainerDetailDTO;
import com.rytways.dto.ContainerGroupDTO;
import com.rytways.model.ContainerDetails;
import com.rytways.model.ContainerMaster;
import com.rytways.model.ExportInvoiceDetail;
import com.rytways.model.ExportInvoiceHdr;
import com.rytways.model.InvoiceDetail;
import com.rytways.model.InvoiceHdr;
import com.rytways.service.ExportInvoiceHdrService;

@RestController
@RequestMapping("/export-invoice")
public class ExportInvoiceHdrController {

	@Autowired
	private ExportInvoiceHdrService exportInvoiceHdrService;

	@PostMapping("/getAllContainerNo")
	public ResponseEntity<List<ContainerMaster>> getAllContainerNo() {
		return new ResponseEntity<List<ContainerMaster>>(exportInvoiceHdrService.getAllContainerNo(), HttpStatus.OK);
	}

	@PostMapping("/loadContainerWiseData")
	public ResponseEntity<List<ContainerGroupDTO>> loadContainerWiseData(@RequestParam Long exportInvoiceHdrId) {
		return new ResponseEntity<List<ContainerGroupDTO>>(
				exportInvoiceHdrService.loadContainerWiseData(exportInvoiceHdrId), HttpStatus.OK);
	}

	@PostMapping("/createNewContainerNo")
	public ResponseEntity<ContainerMaster> createNewContainerNo(@RequestBody ContainerMaster containerMaster) {
		return new ResponseEntity<ContainerMaster>(exportInvoiceHdrService.createNewContainerNo(containerMaster),
				HttpStatus.OK);
	}

	@PostMapping("/getAllExportInvoice")
	public ResponseEntity<List<ExportInvoiceHdr>> getAllExportInvoice() {
		return new ResponseEntity<List<ExportInvoiceHdr>>(exportInvoiceHdrService.getAllExportInvoice(), HttpStatus.OK);
	}

	@PostMapping("/getLastMonthData")
	public ResponseEntity<List<ExportInvoiceHdr>> getLastMonthData() {
		return new ResponseEntity<List<ExportInvoiceHdr>>(exportInvoiceHdrService.getLastMonthData(), HttpStatus.OK);
	}

	@PostMapping("/create")
	public ResponseEntity<Map<String, Object>> createExportInvoice(@RequestBody ExportInvoiceHdr exportInvoiceHdr) {
		Map<String, Object> response = new HashMap<>();
		try {
			ExportInvoiceHdr savedUser = exportInvoiceHdrService.createExportInvoice(exportInvoiceHdr);
			response.put("status", 200);
			response.put("message", "Export Invoice Created Successfully");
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
	public ResponseEntity<Map<String, Object>> updateDeliveryNote(@RequestBody ExportInvoiceHdr exportInvoiceHdr) {
		Map<String, Object> response = new HashMap<>();
		try {
			ExportInvoiceHdr savedUser = exportInvoiceHdrService.updateExportInvoice(exportInvoiceHdr);
			response.put("status", 200);
			response.put("message", "Export Invoice Updated Successfully");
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
	public ResponseEntity<String> cancelExportInvoice(@RequestBody ExportInvoiceHdr exportInvoiceHdr) {
		return new ResponseEntity<String>(exportInvoiceHdrService.cancelExportInvoice(exportInvoiceHdr), HttpStatus.OK);
	}

	@PostMapping("/searchExportInvoice")
	public ResponseEntity<List<ExportInvoiceHdr>> searchExportInvoice(@RequestBody ExportInvoiceHdr exportInvoiceHdr) {
		return new ResponseEntity<List<ExportInvoiceHdr>>(exportInvoiceHdrService.searchExportInvoice(exportInvoiceHdr),
				HttpStatus.OK);
	}

	@PostMapping("/excelReport")
	public ResponseEntity<StreamingResponseBody> excelReport(@RequestBody ExportInvoiceHdr exportInvoiceHdr) {
		StreamingResponseBody responseBody = exportInvoiceHdrService.writeExcel(exportInvoiceHdr);

		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename = Invoice Excel Report.xlsx");

		return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_OCTET_STREAM).body(responseBody);
	}

	// --------------------------CFA Stock Details--------------------------
	@PostMapping("/cfaStockInvoices")
	public List<ExportInvoiceHdr> getPartialInvoices() {

		return exportInvoiceHdrService.getPartialDispatchInvoices();
	}

	@PostMapping("/cfaStockInvoicesForApproval")
	public List<ExportInvoiceHdr> cfaStockInvoicesForApproval() {

		return exportInvoiceHdrService.cfaStockInvoicesForApproval();
	}

	/*
	 * Get Partial Dispatch Invoice Details
	 */
	@PostMapping("/invoice-details/{exportInvoiceHdrId}")
	public List<ExportInvoiceDetail> getInvoiceDetails(@PathVariable Long exportInvoiceHdrId) {

		return exportInvoiceHdrService.getPartialInvoiceDetails(exportInvoiceHdrId);
	}

	/*
	 * Request Status Change
	 */
	@PostMapping("/update-status")
	public String updateStatus(@RequestBody ExportInvoiceHdr hdr) {

		exportInvoiceHdrService.updateInvoiceStatus(hdr);

		return "Approval Request Sent Successfully";
	}

}
