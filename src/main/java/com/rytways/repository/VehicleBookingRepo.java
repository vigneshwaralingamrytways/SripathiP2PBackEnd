package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rytways.model.VehicleBooking;

public interface VehicleBookingRepo extends JpaRepository<VehicleBooking, Long> {
	Optional<VehicleBooking> findByVehicleBookingNo(String vehicleBookingNo);
//	List<VehicleBooking> findByVehicleNumberAndDispatchDateDesc(String vehicleNumber);
	List<VehicleBooking> findByVehicleNumber(String vehicleNumber);
	Optional<VehicleBooking> findTopByVehicleNumberOrderByVehicleBookingIdDesc(String vehicleNumber);
	Optional<VehicleBooking> findByVehicleBookingId(Long vehicleBookingId);
	List<VehicleBooking> findAllByVehicleNumberOrderByVehicleBookingIdDesc(String vehicleNumber);
}
