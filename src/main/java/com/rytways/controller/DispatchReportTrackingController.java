package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.dto.CustomerDispatchDTO;
import com.rytways.dto.DispatchReportRequestDTO;
import com.rytways.dto.ProductDispatchDTO;
import com.rytways.dto.UnitWiseDispatchDTO;
import com.rytways.model.DispatchReportTracking;
import com.rytways.service.DipatchReportTrackingService;

@RestController
@RequestMapping("/dispatch-report")
public class DispatchReportTrackingController {

	@Autowired
	private DipatchReportTrackingService dipatchReportTrackingService;

	// Trigger Dispatch report Manually
	@PostMapping("/dispatchReportTriggerManually")
	public ResponseEntity<String> dispatchReportTriggerManually() {
		dipatchReportTrackingService.runTrackingJob();
		return new ResponseEntity<String>("Dispatch Report Triggered Manully", HttpStatus.OK);
	}

	@PostMapping("/updateStatus")
	public ResponseEntity<?> updateStatus(@RequestBody DispatchReportTracking report) {
		try {
			String response = dipatchReportTrackingService.updateStatus(report);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage()); // send error message to frontend
		}
	}

	@PostMapping("/getLastMonthData")
	public ResponseEntity<List<DispatchReportTracking>> getLastMonthData() {
		return new ResponseEntity<List<DispatchReportTracking>>(dipatchReportTrackingService.getLastMonthData(),
				HttpStatus.OK);
	}

//	@PostMapping("/loadCustomerData")
//	public ResponseEntity<List<LoadOptionsDto>> loadCustomerData() {
//		return new ResponseEntity<List<LoadOptionsDto>>(dipatchReportTrackingService.loadCustomerData(),
//				HttpStatus.OK);
//	}

	@PostMapping("/searchDispatchReport")
	public ResponseEntity<List<DispatchReportTracking>> searchDispatchReport(
			@RequestBody DispatchReportTracking dispatchReportTracking) {
		return new ResponseEntity<List<DispatchReportTracking>>(
				dipatchReportTrackingService.searchDispatchReport(dispatchReportTracking), HttpStatus.OK);
	}

	@PostMapping("/excelReport")
	public ResponseEntity<StreamingResponseBody> excelReport(
			@RequestBody DispatchReportTracking dispatchReportTracking) {
		StreamingResponseBody responseBody = dipatchReportTrackingService.writeExcel(dispatchReportTracking);

		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename = Invoice Excel Report.xlsx");

		return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_OCTET_STREAM).body(responseBody);
	}

	// --------------------------For Unit Wise
	// Report----------------------------------------------------

	@PostMapping("/unit-wise")
	public ResponseEntity<List<UnitWiseDispatchDTO>> getUnitWiseDispatch(@RequestBody DispatchReportRequestDTO dto) {

		return ResponseEntity.ok(dipatchReportTrackingService.getUnitWiseDispatch(dto.getFromDate(), dto.getToDate()));
	}

	@PostMapping("/customer-wise")
	public ResponseEntity<List<CustomerDispatchDTO>> getCustomerUnitWiseDispatch(
			@RequestBody DispatchReportRequestDTO dto) {

		return ResponseEntity.ok(dipatchReportTrackingService.getCustomerUnitWiseDispatch(dto.getUnit(),
				dto.getFromDate(), dto.getToDate()));
	}

	@PostMapping("/product-wise")
	public ResponseEntity<List<ProductDispatchDTO>> getProductWiseDispatch(@RequestBody DispatchReportRequestDTO dto) {

		return ResponseEntity.ok(dipatchReportTrackingService.getProductWiseDispatch(dto.getUnit(), dto.getCustomerId(),
				dto.getDealerId(), dto.getFromDate(), dto.getToDate()));
	}
	
	@PostMapping("/monthly-pending-qty")
	    public ResponseEntity<Double> getMonthlyPendingQty() {
	        Double pendingQty = dipatchReportTrackingService.getMonthlyPendingQty();
	        return ResponseEntity.ok(pendingQty);
	    }
}
