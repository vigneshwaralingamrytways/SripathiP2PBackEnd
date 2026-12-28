package com.rytways.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.DispatchOrderHdr;
import com.rytways.model.VehicleBookingHdr;
import com.rytways.repository.DispatchOrderHdrRepo;
import com.rytways.repository.VehicleBookingHdrRepo;

@Service
public class DispatchDashboardService {

	@Autowired
	private DispatchOrderHdrRepo dispatchOrderHdrRepo;

	@Autowired
	private VehicleBookingHdrRepo vehicleBookingHdrRepo;

	public List<DispatchOrderHdr> getOrdersByDate(LocalDate date) {
		return dispatchOrderHdrRepo.findByDispatchDate(date);
	}

	public List<VehicleBookingHdr> getVehiclesByDate(LocalDate date) {
		return vehicleBookingHdrRepo.findByVehicleBookingDate(date);
	}
}