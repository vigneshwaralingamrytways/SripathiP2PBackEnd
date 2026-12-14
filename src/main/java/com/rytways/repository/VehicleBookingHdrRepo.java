package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.VehicleBookingHdr;

@Repository
public interface VehicleBookingHdrRepo extends JpaRepository<VehicleBookingHdr, Long> {
	@Query("SELECT v FROM VehicleBookingHdr v " + "LEFT JOIN FETCH v.vehicleBookingDetails "
			+ "WHERE v.vehicleBookingHdrId = :id")
	Optional<VehicleBookingHdr> findByIdWithDetails(@Param("id") Long id);

	@Query("SELECT v FROM VehicleBookingHdr v "
			+ "WHERE  v.vehicleBookingHdrId = :id AND  v.vehicleBookingStatusId  in ( 6 ) ")
	Optional<VehicleBookingHdr> getVehicleBookingHdrForLoad(@Param("id") Long id);

	@Query("SELECT DISTINCT v FROM VehicleBookingHdr v " + "JOIN v.vehicleBookingDetails vbd "
			+ "JOIN vbd.dispatchOrderHdr d " + "WHERE d.isDetailSaved = 'Yes' " + "AND d.isInvoiced = 'Yes' "
			+ "AND d.isLoaded = 'No' " + "AND d.isVehicleBooked = 'Yes' " + "AND d.dispatchStatusId = 5")
	List<VehicleBookingHdr> getVehicleBookingHdrUnLoaded();
	
	
	@Modifying
	@Transactional
	@Query("UPDATE VehicleBookingHdr v SET v.vehicleBookingStatusId = 5 WHERE v.vehicleBookingHdrId = :vehicleBookingHdrId")
	int updateStatusToFiveById(@Param("vehicleBookingHdrId") Long vehicleBookingHdrId);
	
	

}