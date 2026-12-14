package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.VehicleBookingDetails;

@Repository
public interface VehicleBookingDetailsRepo extends JpaRepository<VehicleBookingDetails, Long> {

    List<VehicleBookingDetails> findByVehicleBookingHdrId(Long vehicleBookingHdrId);

	List<VehicleBookingDetails> findByDispatchOrderHdrId(Long dispatchHdrId);
}