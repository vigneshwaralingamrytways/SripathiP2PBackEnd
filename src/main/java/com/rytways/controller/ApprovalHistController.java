package com.rytways.controller;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ApprovalProcess;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.DeliveryNoteHdr;
import com.rytways.model.ExportInvoiceHdr;
import com.rytways.model.InvoiceHdr;
import com.rytways.model.PoMaster;
import com.rytways.model.PriceListMasters;
import com.rytways.model.ProformaInvoiceHdr;
import com.rytways.model.PurchaseRequest;
import com.rytways.model.QcComplaintHdr;
import com.rytways.model.RfqHdr;
import com.rytways.model.WeighBridgeDetails;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.service.ApprovalHistoryService;

@RestController
@RequestMapping("/approvalHist")
public class ApprovalHistController {

	private final ApprovalHistoryService appHistService;

	@Autowired
	private ApprovalsHistoryRepo approvalHistRepo;

	@Autowired
	public ApprovalHistController(ApprovalHistoryService appHistService) {
		this.appHistService = appHistService;
	}

	@PostMapping("/update")
	public Map updateOrder(@RequestBody ApprovalsHistory approvalhist) {

		String isSaved = "";

		Map retValues = appHistService.saveHistoryApproval(approvalhist);

		return retValues;

	}

	@PostMapping("/updateIndentApproval")
	public ResponseEntity<?> updateIndApproval(@RequestBody ApprovalsHistory approvalhist) throws Exception {

		try {
			PurchaseRequest result = appHistService.saveHistoryApprovalIndent(approvalhist);

			return ResponseEntity.ok(result);
		} catch (RuntimeException ex) {
//			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", ex.getMessage()));
			Map<String, String> errorMap = new HashMap<>();
			errorMap.put("error", ex.getMessage());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorMap);

		}
	}

	@PostMapping("/updatePoApproval")
	public ResponseEntity<?> updatePoApproval(@RequestBody ApprovalsHistory approvalhist) throws Exception {

		try {
			PoMaster result = appHistService.saveHistoryApprovalPo(approvalhist);

			return ResponseEntity.ok(result);
		} catch (RuntimeException ex) {
//			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", ex.getMessage()));
			Map<String, String> errorMap = new HashMap<>();
			errorMap.put("error", ex.getMessage());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorMap);
		}
	}

	@PostMapping("/listApprovals")
	public List<ApprovalsHistory> listApproval(@RequestBody ApprovalProcess appPro) {

		String isSaved = "";
		List<ApprovalsHistory> appHists = appHistService.listHistoryApprovals(appPro);
		return appHists;

	}

	@PostMapping("/updatePriceApproval")
	public ResponseEntity<?> updatePriceApproval(@RequestBody ApprovalsHistory approvalhist) throws Exception {

		try {
			PriceListMasters result = appHistService.saveHistoryApprovalPrice(approvalhist);

			return ResponseEntity.ok(result);
		} catch (RuntimeException ex) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Collections.singletonMap("error", ex.getMessage()));
		}
	}

	@PostMapping("/updateInvoiceApproval")
	public ResponseEntity<?> updateInvoiceApproval(@RequestBody ApprovalsHistory approvalhist) throws Exception {

		try {
			InvoiceHdr result = appHistService.updateInvoiceApproval(approvalhist);

			return ResponseEntity.ok(result);
		} catch (RuntimeException ex) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Collections.singletonMap("error", ex.getMessage()));
		}
	}
	
	@PostMapping("/updateInvoiceComplaintApproval")
	public ResponseEntity<?> updateInvoiceComplaintApproval(@RequestBody ApprovalsHistory approvalhist) throws Exception {

		try {
			QcComplaintHdr result = appHistService.updateInvoiceComplaintApproval(approvalhist);

			return ResponseEntity.ok(result);
		} catch (RuntimeException ex) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Collections.singletonMap("error", ex.getMessage()));
		}
	}
	
	@PostMapping("/updateRfqApproval")
	public ResponseEntity<?> updateRfqApproval(@RequestBody ApprovalsHistory approvalhist) throws Exception {
		try {
			RfqHdr result = appHistService.updateRfqApproval(approvalhist);
			return ResponseEntity.ok(result);
		} catch (RuntimeException ex) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Collections.singletonMap("error", ex.getMessage()));
		}
	}
	
	@PostMapping("/updateProformaInvoiceApproval")
	public ResponseEntity<?> updateProformaInvoiceApproval(@RequestBody ApprovalsHistory approvalhist) throws Exception {
		try {
			ProformaInvoiceHdr result = appHistService.updateProformaInvoiceApproval(approvalhist);
			return ResponseEntity.ok(result);
		} catch (RuntimeException ex) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Collections.singletonMap("error", ex.getMessage()));
		}
	}
	
	@PostMapping("/updateDeliveryNoteApproval")
	public ResponseEntity<?> updateDeliveryNoteApproval(@RequestBody ApprovalsHistory approvalhist) throws Exception {
		try {
			DeliveryNoteHdr result = appHistService.updateDeliveryNoteApproval(approvalhist);
			return ResponseEntity.ok(result);
		} catch (RuntimeException ex) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Collections.singletonMap("error", ex.getMessage()));
		}
	}
	
	@PostMapping("/updateExportInvoiceApproval")
	public ResponseEntity<?> updateExportInvoiceProcessApproval(@RequestBody ApprovalsHistory approvalhist) throws Exception {
		try {
			ExportInvoiceHdr result = appHistService.updateExportInvoiceProcessApproval(approvalhist);
			return ResponseEntity.ok(result);
		} catch (RuntimeException ex) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Collections.singletonMap("error", ex.getMessage()));
		}
	}
	
	@PostMapping("/updateCfaInvoiceStockApproval")
	public ResponseEntity<?> updateCfaInvoiceStockApproval(@RequestBody ApprovalsHistory approvalhist) throws Exception {
		try {
			ExportInvoiceHdr result = appHistService.updateCfaInvoiceStockApproval(approvalhist);
			return ResponseEntity.ok(result);
		} catch (RuntimeException ex) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Collections.singletonMap("error", ex.getMessage()));
		}
	}
	
	@PostMapping("/updateWeighBridgeApproval")
	public ResponseEntity<?> updateWeighBridgeApproval(@RequestBody ApprovalsHistory approvalhist) throws Exception {
		try {
			WeighBridgeDetails result = appHistService.updateWeighBridgeApproval(approvalhist);
			return ResponseEntity.ok(result);
		} catch (RuntimeException ex) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Collections.singletonMap("error", ex.getMessage()));
		}
	}

}
