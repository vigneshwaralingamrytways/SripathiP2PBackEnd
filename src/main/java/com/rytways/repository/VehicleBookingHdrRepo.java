package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.VehicleBookingHdr;

@Repository
public interface VehicleBookingHdrRepo extends JpaRepository<VehicleBookingHdr, Long> {
	@Query("SELECT v FROM VehicleBookingHdr v " + "LEFT JOIN FETCH v.vehicleBookingDetails "
			+ "WHERE v.vehicleBookingHdrId = :id")
	Optional<VehicleBookingHdr> findByIdWithDetails(@Param("id") Long id);

	@Query("SELECT v FROM VehicleBookingHdr v " + "WHERE v.vehicleBookingStatusId  in ( 1 , 2 , 3 ) ")
	List<VehicleBookingHdr> getVehicleBookingHdrForLoad();
}