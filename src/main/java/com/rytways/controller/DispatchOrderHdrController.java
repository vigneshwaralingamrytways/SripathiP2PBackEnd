package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.CoDetailDTO;
import com.rytways.model.DispatchOrderDetails;
import com.rytways.model.DispatchOrderHdr;
import com.rytways.model.DispatchOrderLoadPosition;
import com.rytways.service.DispatchOrderHdrService;

@RestController
@RequestMapping("/dispatchOrderHdr")

public class DispatchOrderHdrController {

	@Autowired
	private DispatchOrderHdrService dispatchOrderHdrService;

	@GetMapping("/getAll")
	public List<DispatchOrderHdr> getAll() {
		return dispatchOrderHdrService.getAll();
	}

	@PostMapping("/getDOByStatus")
	public List<DispatchOrderHdr> getDOByStatus(@RequestBody DispatchOrderHdr doHdr) {
		return dispatchOrderHdrService.getAllDOHdrByStatus(doHdr);
	}

	@GetMapping("/getDoHdrForInvoice")
	public List<DispatchOrderHdr> getDoHdrForInvoice() {
		return dispatchOrderHdrService.getDoHdrForInvoice();
	}

	@DeleteMapping("/deleteDispatch/{dispatchOrderHdrId}")
	public DispatchOrderHdr deleteDispatch(@PathVariable Long dispatchOrderHdrId) {
		return dispatchOrderHdrService.deleteDispatch(dispatchOrderHdrId);
	}

	@GetMapping("/getNonBookedDo")
	public List<DispatchOrderHdr> getNonBookedDo(@RequestParam(required = false) String units) {
		return dispatchOrderHdrService.getNonBookedDo(units);
	}

	@GetMapping("/getDispatchOrderHdrForDo")
	public ResponseEntity<List<DispatchOrderHdr>> getDispatchOrderHdrForDo() {
		return ResponseEntity.ok(dispatchOrderHdrService.getDispatchOrderHdrForDo());
	}

	@GetMapping("/getAllForDoInvoice")
	public List<DispatchOrderHdr> getAllForDoInvoice() {
		return dispatchOrderHdrService.getAllForDoInvoice();
	}

	@GetMapping("/getLoadsPositionsDetailsId/{dispatchOrderDetailId}")
	public List<DispatchOrderLoadPosition> getLoadsPositionsFoDetailsId(@PathVariable Long dispatchOrderDetailId) {
		return dispatchOrderHdrService.getLoadPositions(dispatchOrderDetailId);
	}

	@GetMapping("/getAllForDo")
	public List<DispatchOrderHdr> getAllForDo() {
		return dispatchOrderHdrService.getAllForDo();
	}

	@GetMapping("/getById/{dispatchOrderId}")
	public ResponseEntity<DispatchOrderHdr> getById(@PathVariable Long dispatchOrderId) {
		DispatchOrderHdr dispatchOrder = dispatchOrderHdrService.getById(dispatchOrderId);
		if (dispatchOrder == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(dispatchOrder);
	}

	@PostMapping("/createDispatch")
	public DispatchOrderHdr save(@RequestBody DispatchOrderHdr dispatchOrder) {
		return dispatchOrderHdrService.createDispatchOrder(dispatchOrder);
	}

	@PostMapping("/updateDispatch")
	public ResponseEntity<DispatchOrderHdr> updateDispatchOrder(@RequestBody DispatchOrderHdr dispatchOrderHdr) {
		DispatchOrderHdr updated = dispatchOrderHdrService.updateDispatchOrder(dispatchOrderHdr);
		return ResponseEntity.ok(updated);
	}

	@PostMapping("/updateLoadPositions")
	public ResponseEntity<DispatchOrderLoadPosition> updateLoadPositions(
			@RequestBody DispatchOrderLoadPosition DispatchOrderLoadPosition) {
		DispatchOrderLoadPosition updated = dispatchOrderHdrService.updateLoadPositions(DispatchOrderLoadPosition);
		return ResponseEntity.ok(updated);
	}

	@PostMapping("/sentForLoad")
	public ResponseEntity<DispatchOrderHdr> sentForLoad(@RequestBody DispatchOrderHdr DispatchOrderHdr) {
		DispatchOrderHdr updated = dispatchOrderHdrService.sentForLoad(DispatchOrderHdr.getDispatchOrderHdrId());
		return ResponseEntity.ok(updated);
	}

	@PostMapping("/searchDispatchOrderHdr")
	public ResponseEntity<List<DispatchOrderHdr>> searchDispatchOrderDetails(@RequestBody DispatchOrderHdr ord) {

		List<DispatchOrderHdr> result = dispatchOrderHdrService.searchDispatchOrderHdr(ord);

		return ResponseEntity.ok(result);
	}

	@PostMapping("/searchDispatchOrderDetails")
	public ResponseEntity<List<DispatchOrderDetails>> searchDispatchOrderDetails(
			@RequestBody DispatchOrderDetails ord) {

		List<DispatchOrderDetails> result = dispatchOrderHdrService.searchDispatchOrderDetails(ord);

		return ResponseEntity.ok(result);
	}

	@PostMapping("/saveLoadPositions")
	public List<DispatchOrderDetails> saveLoadPositions(@RequestBody List<DispatchOrderDetails> dispatchOrderDetails) {
		return dispatchOrderHdrService.saveLoadPositions(dispatchOrderDetails);
	}

	@PutMapping("/updateDispatch/{dispatchOrderId}")
	public ResponseEntity<DispatchOrderHdr> update(@PathVariable Long dispatchOrderId,
			@RequestBody DispatchOrderHdr dispatchOrder) {
		DispatchOrderHdr updated = dispatchOrderHdrService.update(dispatchOrderId, dispatchOrder);
		if (updated == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(updated);
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		if (!dispatchOrderHdrService.delete(id)) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/searchCoDetails")
	public ResponseEntity<List<CoDetailDTO>> searchCoDetails(@RequestBody CoDetailDTO filterDto) {
		List<CoDetailDTO> result = dispatchOrderHdrService.searchCoDetails(filterDto);
		return ResponseEntity.ok(result);
	}
}