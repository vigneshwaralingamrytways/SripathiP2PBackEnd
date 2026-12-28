package com.rytways.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.DispatchOrderHdr;
import com.rytways.model.VehicleBookingHdr;
import com.rytways.service.DispatchDashboardService;

@RestController
@RequestMapping("/dispatchDashboard")
public class DispatchDashboardController {

	@Autowired
	private DispatchDashboardService dispatchDashboardService;

	@PostMapping("/orders")
	public ResponseEntity<List<DispatchOrderHdr>> getOrders(@RequestBody DispatchOrderHdr req) {
		LocalDate targetDate = (req != null && req.getDispatchDate() != null)
				? req.getDispatchDate()
				: LocalDate.now();
		return ResponseEntity.ok(dispatchDashboardService.getOrdersByDate(targetDate));
	}

	@PostMapping("/vehicles")
	public ResponseEntity<List<VehicleBookingHdr>> getVehicles(@RequestBody VehicleBookingHdr req) {
		LocalDate targetDate = (req != null && req.getVehicleBookingDate() != null)
				? req.getVehicleBookingDate()
				: LocalDate.now();
		return ResponseEntity.ok(dispatchDashboardService.getVehiclesByDate(targetDate));
	}
}