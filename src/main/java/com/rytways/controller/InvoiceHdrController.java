package com.rytways.controller;

import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

import com.rytways.dto.CoDetailDTO;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.CfsInvoiceHdr;
import com.rytways.model.CoDetail;
import com.rytways.model.DeliveryNoteHdr;
import com.rytways.model.ExportInvoiceHdr;
import com.rytways.model.InvoiceDetail;
import com.rytways.model.InvoiceDiscount;
import com.rytways.model.InvoiceHdr;
import com.rytways.model.InvoicePayment;
import com.rytways.model.ProformaInvoiceHdr;
import com.rytways.model.RfqHdr;
import com.rytways.repository.FscCertificateDetailsRepo;
import com.rytways.service.InvoiceDetailService;

import net.sf.jasperreports.engine.JRException;

@RequestMapping("/orderInvoice")
@RestController
public class InvoiceHdrController {

	@Autowired
	private InvoiceDetailService invoiceDetailService;

	@Autowired
	private FscCertificateDetailsRepo repo;

	@PostMapping("/loadVoucherTypes/{unit}")
	public ResponseEntity<List<LoadOptionsDto>> loadVoucherTypes(@PathVariable String unit) {
		return new ResponseEntity<List<LoadOptionsDto>>(invoiceDetailService.loadVoucherTypes(unit), HttpStatus.OK);
	}

	@PostMapping("/getDispatchDeliveryLocation")
	public ResponseEntity<List<LoadOptionsStringDto>> getDispatchDeliveryLocation() {
		return new ResponseEntity<List<LoadOptionsStringDto>>(invoiceDetailService.getDispatchDeliveryLocation(),
				HttpStatus.OK);
	}

	@PostMapping("/getCoHdrsByCustomer")
	public ResponseEntity<List<CoDetail>> getCoHdrsByCustomer(@RequestParam Long dealerDirectCustomer,
			@RequestParam Long customer, @RequestParam Long productCategoryId, @RequestParam String isNoteBook) {
		List<CoDetail> invoices = invoiceDetailService.getCoHdrsByCustomer(dealerDirectCustomer, customer,
				productCategoryId, isNoteBook);
		return new ResponseEntity<>(invoices, HttpStatus.OK);
	}

	@PostMapping("/getCoHdrsByCustomerForExp")
	public ResponseEntity<List<CoDetail>> getCoHdrsByCustomerForExp(@RequestParam Long dealerDirectCustomer,
			@RequestParam Long customer, @RequestParam Long productCategoryId, @RequestParam String isNoteBook) {
		List<CoDetail> invoices = invoiceDetailService.getCoHdrsByCustomerForExp(dealerDirectCustomer, customer,
				productCategoryId, isNoteBook);
		return new ResponseEntity<>(invoices, HttpStatus.OK);
	}

	@PostMapping("/getCoHdrsByCustomerForDO")
	public ResponseEntity<List<CoDetailDTO>> getCoHdrsByCustomerForDO(@RequestParam(required = false) Long customerId,
			@RequestParam(required = false) Long dispatchOrderHdrId) {
		List<CoDetailDTO> invoices = invoiceDetailService.getCoHdrsByCustomerForDO(customerId, dispatchOrderHdrId);

		return new ResponseEntity<>(invoices, HttpStatus.OK);
	}

//	@PostMapping("/loadData")
//	public ResponseEntity<List<InvoiceHdr>> loadData() {
//		List<InvoiceHdr> invoiceHdrs = invoiceDetailService.loadData();
//		return new ResponseEntity<>(invoiceHdrs, HttpStatus.OK);
//	}
	@PostMapping("/loadData")
	public ResponseEntity<Page<InvoiceHdr>> loadData(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "25") int size) {
		int safeSize = Math.min(size, 100); // or trust spring config
		Pageable pageable = PageRequest.of(page, safeSize,
				Sort.by(Sort.Order.desc("invoiceDate"), Sort.Order.desc("invoiceId")));
		return ResponseEntity.ok(invoiceDetailService.loadData(pageable));
	}

	@PostMapping("/loadDataForExpInvoice")
	public ResponseEntity<Page<InvoiceHdr>> loadDataForExpInvoice(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "25") int size) {
		int safeSize = Math.min(size, 100);
		Pageable pageable = PageRequest.of(page, safeSize,
				Sort.by(Sort.Order.desc("invoiceDate"), Sort.Order.desc("invoiceId")));
		return ResponseEntity.ok(invoiceDetailService.loadDataForExpInvoice(pageable));
	}

	@PostMapping("/loadUnApprovedData")
	public ResponseEntity<List<InvoiceHdr>> loadUnApprovedData() {
		List<InvoiceHdr> invoiceHdrs = invoiceDetailService.loadUnApprovedData();
		return new ResponseEntity<>(invoiceHdrs, HttpStatus.OK);
	}

	@PostMapping("/getLastMonthData")
	public ResponseEntity<List<InvoiceHdr>> getLastMonthData(@RequestBody InvoiceHdr invoiceHdr) {
		List<InvoiceHdr> invoiceHdrs = invoiceDetailService.getLastMonthData(invoiceHdr);
		return new ResponseEntity<>(invoiceHdrs, HttpStatus.OK);
	}

	@PostMapping("/getLastThreeDaysData")
	public ResponseEntity<List<InvoiceHdr>> getLastThreeDaysData() {
		List<InvoiceHdr> invoiceHdrs = invoiceDetailService.getLastThreeDaysData();
		return new ResponseEntity<>(invoiceHdrs, HttpStatus.OK);
	}

	@PostMapping("/getInvoiceDiscountsByInvoiceItemIds/{invoiceItemIds}")
	public ResponseEntity<List<InvoiceDiscount>> getInvoiceDiscountsByInvoiceItemIds(
			@PathVariable List<Long> invoiceItemIds) {
		List<InvoiceDiscount> invoiceDiscounts = invoiceDetailService
				.getInvoiceDiscountsByInvoiceItemIds(invoiceItemIds);
		return new ResponseEntity<>(invoiceDiscounts, HttpStatus.OK);
	}

	@PostMapping("/getInvoiceDiscountsByInvoiceItemId/{invoiceItemId}")
	public ResponseEntity<List<InvoiceDiscount>> getInvoiceDiscountsByInvoiceItemId(@PathVariable Long invoiceItemId) {
		return new ResponseEntity<>(invoiceDetailService.getInvoiceDiscountsByInvoiceItemId(invoiceItemId),
				HttpStatus.OK);
	}

	// Invoice no may not be unique if you are not pass the company id,
//	@PostMapping("/getInvoicedQtyAndSupplierNameByInvoiceNo")
//	public ResponseEntity<InvoiceDTO> getInvoicedQtyAndSupplierNameByInvoiceNo(@RequestBody InvoiceDTO invoice) {
//		return new ResponseEntity<>(
//				invoiceDetailService.getInvoicedQtyAndSupplierNameByInvoiceNo(invoice.getInvoiceNo()), HttpStatus.OK);
//	}

	@PostMapping("/create")
	public ResponseEntity<Map<String, Object>> createInvoice(@RequestBody InvoiceHdr invoiceHdr) {
		Map<String, Object> response = new HashMap<>();
		try {
			InvoiceHdr savedUser = invoiceDetailService.createInvoice(invoiceHdr);
			response.put("status", 200);
			response.put("message", "Invoice Created Successfully");
			response.put("data", savedUser);
			return ResponseEntity.ok(response);
		} catch (IllegalArgumentException e) {
			response.put("status", 400);
			response.put("message", e.getMessage() != null ? e.getMessage() : "Unexpected null value occurred");
			return ResponseEntity.badRequest().body(response);
		} catch (Exception e) {
			response.put("status", 500);
			response.put("message", e.getMessage() != null ? e.getMessage() : "Unexpected null value occurred");
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@PostMapping("/update")
	public ResponseEntity<Map<String, Object>> updateInvoice(@RequestBody InvoiceHdr invoiceHdr) {
		Map<String, Object> response = new HashMap<>();
		try {
			InvoiceHdr savedUser = invoiceDetailService.updateInvoice(invoiceHdr);
			response.put("status", 200);
			response.put("message", "Invoice Updated Successfully");
			response.put("data", savedUser);
			return ResponseEntity.ok(response);
		} catch (IllegalArgumentException e) {
			response.put("status", 400);
			response.put("message", e.getMessage() != null ? e.getMessage() : "Unexpected null value occurred");
			return ResponseEntity.badRequest().body(response);
		} catch (Exception e) {
			response.put("status", 500);
			response.put("message", e.getMessage() != null ? e.getMessage() : "Unexpected null value occurred");
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@PostMapping("/update-payment")
	public ResponseEntity<Map<String, Object>> updatePaymentInvoice(@RequestBody InvoicePayment invoicePayment) {
		Map<String, Object> response = new HashMap<>();
		try {
			InvoicePayment savedUser = invoiceDetailService.updatePaymentInvoice(invoicePayment);
			response.put("status", 200);
			response.put("message", "Invoice Payment Successfull");
			response.put("data", savedUser);
			return ResponseEntity.ok(response);
		} catch (IllegalArgumentException e) {
			response.put("status", 400);
			response.put("message", e.getMessage() != null ? e.getMessage() : "Unexpected null value occurred");
			return ResponseEntity.badRequest().body(response);
		} catch (Exception e) {
			response.put("status", 500);
			response.put("message", e.getMessage() != null ? e.getMessage() : "Unexpected null value occurred");
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@PostMapping("/cancelInvoice")
	public ResponseEntity<InvoiceHdr> cancelInvoice(@RequestBody InvoiceHdr hdr) {
		return new ResponseEntity<InvoiceHdr>(invoiceDetailService.cancelInvoice(hdr), HttpStatus.OK);
	}

	@PostMapping("/loadStatus")
	public ResponseEntity<List<LoadOptionsDto>> loadStatus() {
		return new ResponseEntity<List<LoadOptionsDto>>(invoiceDetailService.loadStatus(), HttpStatus.OK);
	}

	@PostMapping("/searchInvoice")
	public ResponseEntity<List<InvoiceHdr>> searchInvoice(@RequestBody InvoiceHdr invoiceHdr) {
		return new ResponseEntity<List<InvoiceHdr>>(invoiceDetailService.searchInvoice(invoiceHdr), HttpStatus.OK);
	}

	@PostMapping("/searchInvoiceDetails")
	public ResponseEntity<List<InvoiceDetail>> searchInvoiceDetails(@RequestBody InvoiceDetail invoiceDetail) {
		return new ResponseEntity<List<InvoiceDetail>>(invoiceDetailService.searchInvoiceDetails(invoiceDetail),
				HttpStatus.OK);
	}

	@PostMapping("/reportForInvoice")
	public ResponseEntity<StreamingResponseBody> reportForInvoice(@RequestBody InvoiceHdr invoice)
			throws JRException, FileNotFoundException {
		StreamingResponseBody responseBody = invoiceDetailService.reportForInvoice(invoice);
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						"inline; filename=Document_Report_" + System.currentTimeMillis() + ".pdf")
				.contentType(MediaType.APPLICATION_PDF) // Better to specify PDF
				.body(responseBody);
	}

	@PostMapping("/reportForInvoiceDiscountItemWise")
	public ResponseEntity<StreamingResponseBody> reportForInvoiceDiscountItemWise(@RequestBody InvoiceHdr invoice)
			throws JRException, FileNotFoundException {
		StreamingResponseBody responseBody = invoiceDetailService.reportForInvoiceDiscountItemWise(invoice);
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						"inline; filename=Document_Report_" + System.currentTimeMillis() + ".pdf")
				.contentType(MediaType.APPLICATION_PDF) // Better to specify PDF
				.body(responseBody);
	}

	@PostMapping("/updateStatus/{invoiceId}")
	public ResponseEntity<InvoiceHdr> updateStatus(@PathVariable Long invoiceId) {
		return new ResponseEntity<InvoiceHdr>(invoiceDetailService.updateStatus(invoiceId), HttpStatus.OK);
	}

	@PostMapping("/excelReportWithUnit")
	public ResponseEntity<StreamingResponseBody> excelReportWithUnit(@RequestBody InvoiceHdr invoiceHdr) {
		StreamingResponseBody responseBody = invoiceDetailService.writeExcelWithUnit(invoiceHdr);

		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename = Invoice Excel Report.xlsx");

		return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_OCTET_STREAM).body(responseBody);
	}

	@PostMapping("/trackOrderToInvoice")
	public ResponseEntity<StreamingResponseBody> trackOrderToInvoice(@RequestBody InvoiceDetail invoiceDetail) {
		StreamingResponseBody responseBody = invoiceDetailService.trackOrderToInvoice(invoiceDetail);

		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename = Invoice Excel Report.xlsx");

		return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_OCTET_STREAM).body(responseBody);
	}

	@PostMapping("/excelReport")
	public ResponseEntity<StreamingResponseBody> excelReport(@RequestBody InvoiceHdr invoiceHdr) {
		StreamingResponseBody responseBody = invoiceDetailService.writeExcel(invoiceHdr);

		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename = Invoice Excel Report.xlsx");

		return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_OCTET_STREAM).body(responseBody);
	}

	@PostMapping("/excelReportPartial")
	public ResponseEntity<StreamingResponseBody> excelReportpartial(@RequestBody List<Long> invoiceIds) {

		StreamingResponseBody responseBody = invoiceDetailService.writeExcelPartial(invoiceIds);

		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename = Invoice Excel Report.xlsx");

		return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_OCTET_STREAM).body(responseBody);
	}

	// ----------------FSC----------------------------------------------------
	@PostMapping("/getFscDetails")
	public ResponseEntity<String> getFscDetails() {
		return new ResponseEntity<String>(repo.findById(1l).get().getFscDetails(), HttpStatus.OK);
	}

	// ---------------------RFQ -----------------------------------------------

	@PostMapping("/reportForRfq")
	public ResponseEntity<StreamingResponseBody> reportForRfq(@RequestBody RfqHdr rfqHdr)
			throws JRException, FileNotFoundException {
		StreamingResponseBody responseBody = invoiceDetailService.reportForRfq(rfqHdr);
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						"inline; filename=Document_Report_" + System.currentTimeMillis() + ".pdf")
				.contentType(MediaType.APPLICATION_PDF) // Better to specify PDF
				.body(responseBody);
	}

	// ---------------------Profoma -----------------------------------------------

	@PostMapping("/reportForProfoma")
	public ResponseEntity<StreamingResponseBody> reportForProfoma(@RequestBody ProformaInvoiceHdr proformaInvoiceHdr)
			throws JRException, FileNotFoundException {
		StreamingResponseBody responseBody = invoiceDetailService.reportForProfoma(proformaInvoiceHdr);
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						"inline; filename=Document_Report_" + System.currentTimeMillis() + ".pdf")
				.contentType(MediaType.APPLICATION_PDF) // Better to specify PDF
				.body(responseBody);
	}

	// ---------------------Profoma -----------------------------------------------

	@PostMapping("/reportForCfsInvoice")
	public ResponseEntity<StreamingResponseBody> reportForCfsInvoice(@RequestBody CfsInvoiceHdr cfsInvoiceHdr)
			throws JRException, FileNotFoundException {
		StreamingResponseBody responseBody = invoiceDetailService.reportForCfsInvoice(cfsInvoiceHdr);
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						"inline; filename=Document_Report_" + System.currentTimeMillis() + ".pdf")
				.contentType(MediaType.APPLICATION_PDF) // Better to specify PDF
				.body(responseBody);
	}

	// ---------------------Delivery Note
	// -----------------------------------------------

	@PostMapping("/reportForDeliveryNote")
	public ResponseEntity<StreamingResponseBody> reportForDeliveryNote(@RequestBody DeliveryNoteHdr deliveryNoteHdr)
			throws JRException, FileNotFoundException {
		StreamingResponseBody responseBody = invoiceDetailService.reportForDeliveryNote(deliveryNoteHdr);
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						"inline; filename=Document_Report_" + System.currentTimeMillis() + ".pdf")
				.contentType(MediaType.APPLICATION_PDF) // Better to specify PDF
				.body(responseBody);
	}

	// ---------------------Export Invoice
	// -----------------------------------------------

	@PostMapping("/reportForExportInvoice")
	public ResponseEntity<StreamingResponseBody> reportForExportInvoice(@RequestBody ExportInvoiceHdr exportInvoiceHdr)
			throws JRException, FileNotFoundException {
		StreamingResponseBody responseBody = invoiceDetailService.reportForExportInvoice(exportInvoiceHdr);
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						"inline; filename=Document_Report_" + System.currentTimeMillis() + ".pdf")
				.contentType(MediaType.APPLICATION_PDF) // Better to specify PDF
				.body(responseBody);
	}

}
