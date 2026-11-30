package com.rytways.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rytways.dto.OrderSupportDocDTO;
import com.rytways.model.OrderSupportingDocList;
import com.rytways.model.ReviewOrderDocList;
import com.rytways.service.OrderSupportingDocListService;

@RestController
@RequestMapping("/orderSupportDoc")
public class OrderSupportingDocListController {

	@Autowired
	private OrderSupportingDocListService orderSupportingDocListService;

	@PostMapping("/create")
	public ResponseEntity<OrderSupportingDocList> create(@RequestBody OrderSupportingDocList orderSupportingDocList) {
		return new ResponseEntity<OrderSupportingDocList>(orderSupportingDocListService.create(orderSupportingDocList),
				HttpStatus.OK);
	}

	@PostMapping("/listAll")
	public ResponseEntity<List<OrderSupportingDocList>> listAll() {
		return new ResponseEntity<List<OrderSupportingDocList>>(orderSupportingDocListService.listAll(), HttpStatus.OK);
	}

	// Document Table List

	// 1) Checklist (default doc names + upload status)
	@PostMapping("/getOrderDocs/{orderType}/{customerId}")
	public List<OrderSupportDocDTO> getChecklist(@PathVariable String orderType, @PathVariable Long customerId) {
		return orderSupportingDocListService.getChecklist(orderType, customerId);
	}

	// 2) Upload
	@PostMapping("/upload")
	public ResponseEntity<OrderSupportDocDTO> upload(@RequestParam("orderDocId") Long orderDocId,
			@RequestParam("customerId") Long customerId, @RequestParam("orderType") String orderType,
			@RequestParam("file") MultipartFile file,@RequestParam("orderOrInvoiceNo") String orderOrInvoiceNo) throws IOException {
		ReviewOrderDocList d = orderSupportingDocListService.upload(orderDocId, customerId, orderType, file,orderOrInvoiceNo);
		// return minimal info for UI to refresh the row
		OrderSupportDocDTO dto = new OrderSupportDocDTO(d.getOrderDocId(),
				d.getOrderSupportingDocList().getDocumentName(), d.getOrderSupportingDocList().getSubType(), d.getId(),
				d.getGeneratedFileName(), d.getFilePath(), d.getMimeType(), d.getCreatedAt());
		return ResponseEntity.ok(dto);
	}

	// 3) Download
	@PostMapping("/download/{documentId}")
	public ResponseEntity<byte[]> download(@PathVariable Long documentId) throws IOException {
		OrderSupportingDocListService.ResourceWithName r = orderSupportingDocListService.download(documentId);
		return ResponseEntity.ok()
				.header("Content-Disposition",
						"attachment; filename=\"" + (r.originalName == null ? "file" : r.originalName) + "\"")
				.header("Content-Type", r.mimeType == null ? "application/octet-stream" : r.mimeType).body(r.bytes);
	}

	// 4) Delete
	@DeleteMapping("/delete/{id}")
	public ResponseEntity<Void> delete(@PathVariable("id") Long id) throws IOException {
		orderSupportingDocListService.delete(id);
		return ResponseEntity.noContent().build();
	}
	
	@PostMapping("/search")
	public ResponseEntity<List<OrderSupportingDocList>> searchOrderDocs(
			@RequestBody OrderSupportingDocList orderSupportingDocList) {
		return new ResponseEntity<List<OrderSupportingDocList>>(
				orderSupportingDocListService.searchOrderDocs(orderSupportingDocList), HttpStatus.OK);
	}
}
