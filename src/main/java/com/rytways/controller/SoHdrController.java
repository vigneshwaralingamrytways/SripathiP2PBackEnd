package com.rytways.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.dto.TrackStatusTotalWeightDTO;
import com.rytways.model.SoDetail;
import com.rytways.model.SoHdr;
import com.rytways.mssql.model.TIndentDet;
import com.rytways.mssql.model.TIndentHdr;
import com.rytways.service.SoHdrService;

@RestController
@RequestMapping("/soHdr")
public class SoHdrController {

	@Autowired
	private SoHdrService soHdrService;

	@PostMapping("/getLastTwoMonthsHeaderDetails")
	private ResponseEntity<List<TIndentHdr>> getLastTwoMonthsHeaderDetails() {
		return new ResponseEntity<List<TIndentHdr>>(soHdrService.getLastTwoMonthsHeaderDetails(), HttpStatus.OK);
	}

	@PostMapping("/getOrderDetailsByIndentNo/{indentNo}")
	private ResponseEntity<List<TIndentDet>> getOrderDetailsByIndentNo(@PathVariable String indentNo) {
		return new ResponseEntity<List<TIndentDet>>(soHdrService.getOrderDetailsByIndentNo(indentNo), HttpStatus.OK);
	}

	@PostMapping("/getAllOrderItemStatusByIndentNoAndItemCode")
	private ResponseEntity<List<TrackStatusTotalWeightDTO>> getAllOrderItemStatusByIndentNoAndItemCode(
			@RequestBody SoDetail det) {
		return new ResponseEntity<List<TrackStatusTotalWeightDTO>>(
				soHdrService.getAllOrderItemStatusByIndentNoAndItemCode(det.getItemCode(), det.getSoHdr().getSoNo(),
						det.getModeOfPacking(), det.getUnit()),
				HttpStatus.OK);
	}

	@PostMapping("/getPlannedQtyByIndentNoAndItemCode")
	private ResponseEntity<String> getPlannedQtyByIndentNoAndItemCode(@RequestBody SoDetail det) {
		return new ResponseEntity<String>(soHdrService.getPlannedQtyByIndentNoAndItemCode(det.getItemCode(),
				det.getSoHdr().getSoNo(), det.getUnit()), HttpStatus.OK);
	}

	@PostMapping("/getAllOrderItemStatusByIndentNoAndItemCodeForCo")
	private ResponseEntity<List<TrackStatusTotalWeightDTO>> getAllOrderItemStatusByIndentNoAndItemCodeForCo(
			@RequestBody TIndentDet det) {
		return new ResponseEntity<List<TrackStatusTotalWeightDTO>>(
				soHdrService.getAllOrderItemStatusByIndentNoAndItemCodeForCo(det.getNewItemCode(), det.getIndentNo(),
						det.getColor(), det.getItemCode()),
				HttpStatus.OK);
	}

	@PostMapping("/getAllSoHeaders")
	private ResponseEntity<List<SoHdr>> getAllSoHeaders() {
		return new ResponseEntity<List<SoHdr>>(soHdrService.getAllSoHeaders(), HttpStatus.OK);
	}

	@PostMapping("/getAllSoHeadersPaged")
	private ResponseEntity<Map<String, Object>> getAllSoHeadersPaged(@RequestBody Map<String, Object> req) {
		int page = Integer.parseInt(String.valueOf(req.getOrDefault("page", 0)));
		int size = Integer.parseInt(String.valueOf(req.getOrDefault("size", 25)));
		Page<SoHdr> result = soHdrService.getAllSoHeadersPaged(page, size);
		Map<String, Object> body = new HashMap<>();
		body.put("content", result.getContent());
		body.put("totalElements", result.getTotalElements());
		return new ResponseEntity<>(body, HttpStatus.OK);
	}

	@PostMapping("/OrderPreviewPdf")
	public ResponseEntity<?> downloadOrderPreviewPdf(@RequestBody SoHdr soHdr) {
		try {
			byte[] pdfBytes = soHdrService.reportForOrderPreview(soHdr);
			return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Order_Preview.pdf")
					.contentType(MediaType.APPLICATION_PDF).body(pdfBytes);
		} catch (Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping("/getMappedSoHeaders")
	private ResponseEntity<List<SoHdr>> getMappedSoHeaders() {
		return new ResponseEntity<List<SoHdr>>(soHdrService.getMappedSoHeaders(), HttpStatus.OK);
	}

	@PostMapping("/searchSoHeaders")
	private ResponseEntity<List<SoHdr>> searchSoHeaders(@RequestBody SoHdr sohdr) {
		return new ResponseEntity<List<SoHdr>>(soHdrService.searchSoHeaders(sohdr), HttpStatus.OK);
	}

	@PostMapping("/searchMappedSoHeaders")
	private ResponseEntity<List<SoHdr>> searchMappedSoHeaders(@RequestBody SoHdr sohdr) {
		return new ResponseEntity<List<SoHdr>>(soHdrService.searchMappedSoHeaders(sohdr), HttpStatus.OK);
	}

	@PostMapping("/searchOldOrders")
	private ResponseEntity<List<TIndentHdr>> searchOldOrders(@RequestBody TIndentHdr oldOrder) {
		return new ResponseEntity<List<TIndentHdr>>(soHdrService.searchOldOrders(oldOrder), HttpStatus.OK);
	}

	// ------------------SWAP SIZES----------------------------------------------
	@PostMapping("/swapSizes")
	public ResponseEntity<SoDetail> swapSizes(@RequestBody SoDetail soDetails) {
		return new ResponseEntity<SoDetail>(soHdrService.swapSizes(soDetails), HttpStatus.OK);
	}

	@PostMapping("/ammendOrderItems")
	private ResponseEntity<SoHdr> ammendOrderItems(@RequestBody SoHdr sohdr) {
		return new ResponseEntity<SoHdr>(soHdrService.ammendOrderItems(sohdr), HttpStatus.OK);
	}

//	// -----------------------SHEET
//	// DASHBOARD----------------------------------------
//
//	@PostMapping("/loadUnitForSheetDashboard")
//	private ResponseEntity<List<UnitWiseDetailsDTO>> loadUnitForSheetDashboard(
//			@RequestBody SheetDashBoardSearchDTO dto) {
//		return new ResponseEntity<List<UnitWiseDetailsDTO>>(soHdrService.loadUnitForSheetDashboard(dto), HttpStatus.OK);
//	}
//
//	@PostMapping("/loadSheetDashboard")
//	private ResponseEntity<List<ProductDetailsDTO>> loadSheetDashboard(@RequestBody UnitWiseDetailsDTO dto) {
//		return new ResponseEntity<List<ProductDetailsDTO>>(
//				soHdrService.loadSheetDashboard(dto.getFromDate(), dto.getToDate(), dto.getUnit()), HttpStatus.OK);
//	}
//
//	@PostMapping("/loadGsmWise")
//	private ResponseEntity<List<GsmWiseDetailsDTO>> loadGsmWise(@RequestBody ProductDetailsDTO dto) {
//		return new ResponseEntity<List<GsmWiseDetailsDTO>>(
//				soHdrService.loadGsmWise(dto.getFromDate(), dto.getToDate(), dto.getUnit(), dto.getProduct()),
//				HttpStatus.OK);
//	}
//
//	@PostMapping("/loadSizeWise")
//	private ResponseEntity<List<SizeWiseDetailsDTO>> loadSizeWise(@RequestBody GsmWiseDetailsDTO dto) {
//		return new ResponseEntity<List<SizeWiseDetailsDTO>>(soHdrService.loadSizeWise(dto.getFromDate(),
//				dto.getToDate(), dto.getUnit(), dto.getProduct(), dto.getGsm()), HttpStatus.OK);
//	}
}
