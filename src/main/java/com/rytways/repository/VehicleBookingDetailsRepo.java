package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.VehicleBookingDetails;

@Repository
public interface VehicleBookingDetailsRepo extends JpaRepository<VehicleBookingDetails, Long> {

	List<VehicleBookingDetails> findByVehicleBookingHdrId(Long vehicleBookingHdrId);

	List<VehicleBookingDetails> findByDispatchOrderHdrId(Long dispatchHdrId);

	@Query("SELECT d.vehicleBookingHdrId FROM VehicleBookingDetails d "
			+ "WHERE d.dispatchOrderHdrId = :dispatchOrderHdrId")
	Optional<Long> findVehicleBookingHdrIdByDispatchOrderHdrId(@Param("dispatchOrderHdrId") Long dispatchOrderHdrId);
}