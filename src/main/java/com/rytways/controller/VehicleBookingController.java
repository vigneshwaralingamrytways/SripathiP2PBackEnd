package com.rytways.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.BookedDispatchDetailDTO;
import com.rytways.dto.VehicleBookingDTO;
import com.rytways.model.DispatchGateEntry;
import com.rytways.model.DispatchOrderHdr;
import com.rytways.model.VehicleBookingHdr;
import com.rytways.service.VehicleBookingService;

@RestController
@RequestMapping("/vehicleBooking")

public class VehicleBookingController {

	@Autowired
	private VehicleBookingService vehicleBookingService;

//	@PostMapping("/bookVehicle")
//	public ResponseEntity<VehicleBooking> bookVehicle(@RequestBody VehicleBooking vehicleBooking) {
//		VehicleBooking VehicleBooked = VehicleBookingService.bookVehicle(vehicleBooking);
//		return ResponseEntity.ok(VehicleBooked);
//	}
	@PostMapping("/bookVehicle")
	public ResponseEntity<VehicleBookingHdr> bookVehicle(@RequestBody VehicleBookingHdr vehicleBookingHdr) {
		VehicleBookingHdr booked = vehicleBookingService.bookVehicle(vehicleBookingHdr);
		return ResponseEntity.ok(booked);
	}

	@PostMapping("/updateVehicle")
	public ResponseEntity<VehicleBookingHdr> updateVehicle(@RequestBody VehicleBookingHdr vehicleBookingHdr) {
		VehicleBookingHdr updated = vehicleBookingService.updateVehicle(vehicleBookingHdr);
		return ResponseEntity.ok(updated);
	}

	@DeleteMapping("/deleteBooking/{vehicleBookingHdrId}")
	public ResponseEntity<?> deleteBooking(@PathVariable Long vehicleBookingHdrId) {
		Map<String, Object> response = new HashMap<>();
		try {
			vehicleBookingService.deleteVehicleBookingAndDetails(vehicleBookingHdrId);
			response.put("status", "success");
			response.put("message", "Vehicle Booking Deleted successfully");
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			response.put("status", "failed");
			response.put("message", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@PostMapping("/setStatus")
	public ResponseEntity<VehicleBookingHdr> setStatus(@RequestBody VehicleBookingHdr vehicleBookingHdr) {
		VehicleBookingHdr booked = vehicleBookingService.setStatus(vehicleBookingHdr);
		return ResponseEntity.ok(booked);
	}

	@PostMapping("/addDispatchOrders/{vehicleBookingHdrId}")
	public ResponseEntity<Map<String, Object>> addDispatchOrders(@PathVariable Long vehicleBookingHdrId,
			@RequestBody List<Long> dispatchOrderHdrIds) {
		Map<String, Object> response = new HashMap<>();
		try {
			vehicleBookingService.addDispatchOrdersToBooking(vehicleBookingHdrId, dispatchOrderHdrIds);
			response.put("status", "success");
			response.put("message", "Dispatch orders added successfully");
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			response.put("status", "failed");
			response.put("message", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@GetMapping("/getAllBookedVehicle")
	public ResponseEntity<List<VehicleBookingHdr>> getAllBookedVehicle() {
//		List<VehicleBookingDTO> VehicleBooked = vehicleBookingService.getAllBooking();

		List<VehicleBookingHdr> VehicleBooked = vehicleBookingService.getAllBookingHdr();
		return ResponseEntity.ok(VehicleBooked);
	}

	@GetMapping("/getVehicleBookingHdrInvoiced")
	public ResponseEntity<List<VehicleBookingHdr>> getVehicleBookingHdrInvoiced() {
		List<VehicleBookingHdr> VehicleBooked = vehicleBookingService.getVehicleBookingHdrInvoiced();
		return ResponseEntity.ok(VehicleBooked);
	}

	@GetMapping("/getVehicleBookingHdrNonInvoiced")
	public ResponseEntity<List<VehicleBookingHdr>> getVehicleBookingHdrNonInvoiced() {
		List<VehicleBookingHdr> VehicleBooked = vehicleBookingService.getVehicleBookingHdrNonInvoiced();
		return ResponseEntity.ok(VehicleBooked);
	}

	@PostMapping("/searchVehicleBooking")
	public ResponseEntity<List<VehicleBookingHdr>> searchVehicleBooking(
			@RequestBody VehicleBookingHdr VehicleBookingHdr) {
		return ResponseEntity.ok(vehicleBookingService.searchVehicleBookings(VehicleBookingHdr));
	}

	@PostMapping("/sendForApproval")
	public ResponseEntity<VehicleBookingHdr> sendForApproval(@RequestBody DispatchGateEntry req) {
		VehicleBookingHdr updated = vehicleBookingService.sendForApproval(req);
		return ResponseEntity.ok(updated);
	}

	@GetMapping("/getVehicleBookingHdrForApproval")
	public ResponseEntity<List<VehicleBookingHdr>> getVehicleBookingHdrForApproval() {
		List<VehicleBookingHdr> list = vehicleBookingService.getVehicleBookingHdrForApproval();
		return ResponseEntity.ok(list);
	}

	@GetMapping("/getUnLoadedVehicle")
	public ResponseEntity<List<VehicleBookingDTO>> getUnLoadedVehicle() {
		List<VehicleBookingDTO> VehicleBooked = vehicleBookingService.getUnLoadedVehicle();
		return ResponseEntity.ok(VehicleBooked);
	}

	@GetMapping("/getLoadedVehicle")
	public ResponseEntity<List<VehicleBookingDTO>> getLoadedVehicle() {
		List<VehicleBookingDTO> VehicleBooked = vehicleBookingService.getLoadedVehicle();
		return ResponseEntity.ok(VehicleBooked);
	}

//	@GetMapping("/getAllBookingForLoading/{vehicleBookingHdrId}")
//	public ResponseEntity<List<VehicleBookingDTO>> getAllBookingForLoading(@PathVariable Long vehicleBookingHdrId) {
//		List<VehicleBookingDTO> VehicleBooked = vehicleBookingService.getAllBookingForLoading(vehicleBookingHdrId);
//		return ResponseEntity.ok(VehicleBooked);
//	}

	@GetMapping("/getVehicleBookingByHdrId/{vehicleBookingHdrId}")
	public ResponseEntity<VehicleBookingHdr> getVehicleBookingByHdrId(@PathVariable Long vehicleBookingHdrId) {
		VehicleBookingHdr VehicleBooked = vehicleBookingService.getbookingDetails(vehicleBookingHdrId);
		return ResponseEntity.ok(VehicleBooked);
	}

	@GetMapping("/getBookedDispatchDetails/{vehicleBookingHdrId}")
	public List<BookedDispatchDetailDTO> getBookedDispatchDetails(@PathVariable Long vehicleBookingHdrId) {
		return vehicleBookingService.getBookedDispatchDetailsByBookingId(vehicleBookingHdrId);
	}

	@GetMapping("/getBookedDispatchDetailsForLoaded/{vehicleBookingHdrId}")
	public List<BookedDispatchDetailDTO> getBookedDispatchDetailsForLoaded(@PathVariable Long vehicleBookingHdrId) {
		return vehicleBookingService.getBookedDispatchDetailsForLoadedByBookingId(vehicleBookingHdrId);
	}

	@GetMapping("/getEditDispatchOrders/{vehicleBookingHdrId}")
	public List<DispatchOrderHdr> getEditDispatchOrders(@PathVariable Long vehicleBookingHdrId) {
		return vehicleBookingService.getEditDispatchOrdersByBookingId(vehicleBookingHdrId);
	}
}
