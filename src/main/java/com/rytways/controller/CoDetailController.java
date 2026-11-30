package com.rytways.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.model.CoDetail;
import com.rytways.model.CoDetailTransaction;
import com.rytways.model.ItemStatus;
import com.rytways.model.SoDetail;
import com.rytways.model.SoDetailOld;
import com.rytways.model.SoStatusMaster;
import com.rytways.service.CoDetailService;

@RestController
@RequestMapping("/api/orderItemsForTest")
public class CoDetailController {

	@Autowired
	private CoDetailService orderItemService;

	@PostMapping("/getAllOrderItemsForCustomer")
	public List<CoDetail> getAllOrderItemsForCustomer() {
		return orderItemService.getAllOrderItemsForCustomer();
	}

	@PostMapping("/getAllOrderItemsByOrderTypeForCustomer")
	public List<CoDetail> getAllOrderItemsByOrderTypeForCustomer(@RequestParam("orderType") String orderType) {
		return orderItemService.getAllOrderItemsByOrderTypeForCustomer(orderType);
	}

	@PostMapping("/getAllOrderItemsById")
	public List<CoDetail> getAllOrderItemsById() {
		return orderItemService.getAllOrderItemsById();
	}

	@PostMapping("/searchOrderDetailsForCustomer")
	public ResponseEntity<List<CoDetail>> searchOrderDetailsForCustomer(@RequestBody CoDetail coDetail) {
		List<CoDetail> options = orderItemService.searchOrderDetailsForCustomer(coDetail);
		return new ResponseEntity<>(options, HttpStatus.OK);
	}

	@PostMapping("/getCancelledLineItems")
	public ResponseEntity<List<CoDetailTransaction>> getCancelledLineItems() {
		List<CoDetailTransaction> options = orderItemService.getCancelledLineItems();
		return new ResponseEntity<>(options, HttpStatus.OK);
	}

	@PostMapping("/searchCancelledLineItems")
	public ResponseEntity<List<CoDetailTransaction>> searchCancelledLineItems(
			@RequestBody CoDetailTransaction coDetailTransaction) {
		List<CoDetailTransaction> options = orderItemService.searchCancelledLineItems(coDetailTransaction);
		return new ResponseEntity<>(options, HttpStatus.OK);
	}

	// --------------------So Detail---------------------------------
	@PostMapping("/getAllNewSoDetails")
	public List<SoDetail> getAllNewSoDetails() {
		return orderItemService.getAllNewSoDetails();
	}

	@PostMapping("/searchNewSoDetails")
	public ResponseEntity<List<SoDetail>> searchNewSoDetails(@RequestBody SoDetail soDetail) {
		List<SoDetail> options = orderItemService.searchNewSoDetails(soDetail);
		return new ResponseEntity<>(options, HttpStatus.OK);
	}

	// ----------------------SoDetails OLD--------------------------------

	@PostMapping("/getAllSoDetails")
	public ResponseEntity<String> getAllSoDetails() {
		orderItemService.getAllSoDetail();
		return new ResponseEntity<String>("Sent Successfully", HttpStatus.OK);
	}

	@PostMapping("/getAllOrderItems")
	public List<SoDetailOld> getAllOrderItems() {
		return orderItemService.getAllOrderItems();
	}

	@PostMapping("/getAllOrderItemsByOrderMasterId/{orderMasterId}")
	public List<SoDetailOld> getAllOrderItemsByOrderMasterId(@PathVariable Long orderMasterId) {
		return orderItemService.getAllOrderItemsByOrderMasterId(orderMasterId);
	}

	@PostMapping("/getAllOrderItemsByPoNo/{poNo}")
	public List<SoDetailOld> getAllOrderItemsByPoNo(@PathVariable String poNo) {
		return orderItemService.getAllOrderItemsByPoNo(poNo);
	}

	@PostMapping("/getAllOrderItemStatusByIndentNoAndItemCode")
	public ResponseEntity<List<ItemStatus>> getAllOrderItemStatusByIndentNoAndItemCode(
			@RequestBody SoDetailOld orderItem) {
		return new ResponseEntity<List<ItemStatus>>(
				orderItemService.getAllOrderItemStatusByIndentNoAndItemCode(orderItem), HttpStatus.OK);
	}

	@PostMapping("/getAllOrderStatus")
	public ResponseEntity<List<SoStatusMaster>> getAllOrderStatus() {
		return new ResponseEntity<List<SoStatusMaster>>(orderItemService.getAllOrderStatus(), HttpStatus.OK);
	}

	@GetMapping("/{orderItemId}")
	public Optional<SoDetailOld> getOrderItemById(@PathVariable Long orderItemId) {
		return orderItemService.getOrderItemById(orderItemId);
	}

	@PostMapping("/update")
	public CoDetail updateOrderItem(@RequestBody CoDetail coDetail) {
		return orderItemService.updateOrderItem(coDetail);
	}

	@PostMapping("/create")
	public SoDetailOld saveOrderItem(@RequestBody SoDetailOld orderItem) {
		return orderItemService.saveOrderItem(orderItem);
	}

	@PostMapping("/searchOrderItemDetails")
	public ResponseEntity<List<SoDetailOld>> searchOrderItemDetails(@RequestBody SoDetailOld ord) {
		return new ResponseEntity<List<SoDetailOld>>(orderItemService.searchOrderItemDetails(ord), HttpStatus.OK);
	}

	@PostMapping("/validateUnitWiseQty")
	public ResponseEntity<String> validateUnitWiseQty(@RequestBody CoDetail coDetail) {
		return new ResponseEntity<String>(orderItemService.validateUnitWiseQty(coDetail), HttpStatus.OK);
	}

	// =============== CO Detail ================
	@PostMapping("/searchBackLogOrder")
	public ResponseEntity<List<CoDetail>> searchBackLogOrder(@RequestBody CoDetail coDetail) {
		return new ResponseEntity<List<CoDetail>>(orderItemService.searchBackLogOrder(coDetail), HttpStatus.OK);
	}

	@PostMapping("/trackBackLogOrder")
	public ResponseEntity<StreamingResponseBody> trackBackLogOrder(@RequestBody CoDetail coDetail) {
//			StreamingResponseBody responseBody = orderItemService.trackBackLogOrder(coDetail);
//
//			HttpHeaders headers = new HttpHeaders();
//			headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename = Invoice Excel Report.xlsx");
//
//			return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_OCTET_STREAM).body(responseBody);
		try {
			StreamingResponseBody responseBody = orderItemService.trackBackLogOrder(coDetail);

			HttpHeaders headers = new HttpHeaders();

			String fileName = "Yes".equalsIgnoreCase(coDetail.getIsBalNeed()) ? "TrackBackLogOrder.xlsx"
					: "TrackOrderToInvoice.xlsx";
			headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName);

			return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_OCTET_STREAM)
					.body(responseBody);

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.internalServerError().build();
		}
	}

	@PostMapping("/updateStatus/{rowId}/{status}")
	public ResponseEntity<CoDetail> updateStatus(@PathVariable Long rowId, @PathVariable String status) {

		return new ResponseEntity<CoDetail>(orderItemService.updateOrderItemStatus(rowId, status), HttpStatus.OK);

	}

	@PostMapping("/reportForOrder/{coDetailId}")
	public ResponseEntity<StreamingResponseBody> reportForOrder(@PathVariable Long coDetailId) {

		try {
			StreamingResponseBody responseBody = orderItemService.reportForOrderById(coDetailId);
			return ResponseEntity.ok()
					.header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=Order_Report_" + coDetailId + ".pdf")
					.contentType(MediaType.APPLICATION_PDF).body(responseBody);
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.internalServerError().build();
		}
	}

}
