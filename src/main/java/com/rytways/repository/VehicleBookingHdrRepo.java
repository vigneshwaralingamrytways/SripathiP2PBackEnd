package com.rytways.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.SoHdrOld;
import com.rytways.model.VehicleBookingHdr;

@Repository
public interface VehicleBookingHdrRepo extends JpaRepository<VehicleBookingHdr, Long> , JpaSpecificationExecutor<VehicleBookingHdr>{
	@Query("SELECT v FROM VehicleBookingHdr v " + "LEFT JOIN FETCH v.vehicleBookingDetails "
			+ "WHERE v.vehicleBookingHdrId = :id")
	Optional<VehicleBookingHdr> findByIdWithDetails(@Param("id") Long id);

	@Query("SELECT v FROM VehicleBookingHdr v "
			+ "WHERE  v.vehicleBookingHdrId = :id AND  v.vehicleBookingStatusId  in ( 9 ) ") // 6to 9 chnaged
	Optional<VehicleBookingHdr> getVehicleBookingHdrForLoad(@Param("id") Long id);

	@Query("SELECT v FROM VehicleBookingHdr v "
			+ "WHERE   v.vehicleBookingStatusId  in ( 6,7,8 ) AND  v.isInvoiced = 'YES' ")
	List<VehicleBookingHdr> getVehicleBookingHdrInvoiced();

	@Query("SELECT v FROM VehicleBookingHdr v "
			+ "WHERE   v.vehicleBookingStatusId  not in ( 6 ) AND  v.isInvoiced = 'No'  ")
	List<VehicleBookingHdr> getVehicleBookingHdrNonInvoiced();

	@Query("SELECT v FROM VehicleBookingHdr v " + "WHERE v.vehicleBookingStatusId in ( 10) "
			+ "AND  v.isInvoiced = 'YES'")
	List<VehicleBookingHdr> getVehicleBookingHdrForApproval();

	@Query("SELECT DISTINCT v FROM VehicleBookingHdr v "
			+ "LEFT JOIN DispatchGateEntry g ON g.vehicleBookingHdrId = v.vehicleBookingHdrId "
			+ "WHERE v.vehicleBookingStatusId NOT IN (6) " + "AND ( " + "  v.vehicleBookingDate = :today "
			+ "  OR (g.inTime >= :todayStart AND g.inTime < :tomorrowStart) "
			+ "  OR (g.inTime >= :yesterdayStart AND g.inTime < :todayStart AND g.outTime IS NULL) " + ")")
	List<VehicleBookingHdr> getVehicleBookingHdrNonInvoiced(@Param("today") LocalDate today,
			@Param("todayStart") LocalDateTime todayStart, @Param("tomorrowStart") LocalDateTime tomorrowStart,
			@Param("yesterdayStart") LocalDateTime yesterdayStart);

	@Query("SELECT v FROM VehicleBookingHdr v "
			+ "WHERE  v.vehicleBookingHdrId = :id AND  v.vehicleBookingStatusId  in ( 4 ) ") // 6to 9 chnaged
	Optional<VehicleBookingHdr> getVehicleBookingHdrForLoaded(@Param("id") Long id);

//	@Query("SELECT DISTINCT v FROM VehicleBookingHdr v " + "JOIN v.vehicleBookingDetails d "
//			+ "JOIN d.dispatchOrderHdr doh " + "WHERE v.vehicleBookingHdrId = :id " + "AND doh.dispatchStatusId = 7")
//	Optional<VehicleBookingHdr> getVehicleBookingHdrForLoad(@Param("id") Long id);

//	@Query("SELECT DISTINCT v FROM VehicleBookingHdr v " + "JOIN v.vehicleBookingDetails vbd "
//			+ "JOIN vbd.dispatchOrderHdr d " + "WHERE d.isDetailSaved = 'Yes' " + "AND d.isInvoiced = 'Yes' "
//			+ "AND d.isLoaded = 'No' " + "AND d.isVehicleBooked = 'Yes' " + "AND d.dispatchStatusId = 5")
//	List<VehicleBookingHdr> getVehicleBookingHdrUnLoaded();

//	@Query("SELECT DISTINCT v FROM VehicleBookingHdr v " + "JOIN v.vehicleBookingDetails vbd "
//			+ "JOIN vbd.dispatchOrderHdr d " + "JOIN d.dispatchOrderDetails dod " + "WHERE d.isDetailSaved = 'Yes' "
//			+ "AND d.isInvoiced = 'Yes' " + "AND (d.isLoaded = 'No' OR d.isLoaded IS NULL) "
//			+ "AND d.isVehicleBooked = 'Yes' " + "AND d.dispatchStatusId = 5 "
//			+ "AND (dod.isLoaded = 'No' OR dod.isLoaded IS NULL)")
//	List<VehicleBookingHdr> getVehicleBookingHdrUnLoaded();

	@Query("SELECT DISTINCT v FROM VehicleBookingHdr v " + "JOIN v.vehicleBookingDetails vbd "
			+ "JOIN vbd.dispatchOrderHdr d " + "WHERE d.isDetailSaved = 'Yes' " + "AND d.isInvoiced = 'No' "// Yes to no
			+ "AND d.isLoaded = 'No' " + "AND d.isVehicleBooked = 'Yes' " + "AND d.dispatchStatusId = 7 "// 5 to7
			+ "AND EXISTS (" + "    SELECT 1 FROM VehicleBookingDetails vbd2 " + "    JOIN vbd2.dispatchOrderHdr d2 "
			+ "    JOIN d2.dispatchOrderDetails dod2 "
			+ "    WHERE vbd2.vehicleBookingHdr.vehicleBookingHdrId = v.vehicleBookingHdrId "
			+ "    AND dod2.isLoaded = 'No'" + ")")
	List<VehicleBookingHdr> getVehicleBookingHdrUnLoaded();

	@Query("SELECT DISTINCT v FROM VehicleBookingHdr v " + "JOIN v.vehicleBookingDetails vbd "
			+ "JOIN vbd.dispatchOrderHdr d " + "WHERE d.isDetailSaved = 'Yes'  " + "AND d.isLoaded = 'Yes' "
			+ "AND d.isVehicleBooked = 'Yes' " + "AND d.dispatchStatusId = 6 AND v.vehicleBookingStatusId = 4 ")
	List<VehicleBookingHdr> getVehicleBookingHdrLoaded();

	@Modifying
	@Transactional
	@Query("UPDATE VehicleBookingHdr v SET v.vehicleBookingStatusId = 5 WHERE v.vehicleBookingHdrId = :vehicleBookingHdrId")
	int updateStatusToFiveById(@Param("vehicleBookingHdrId") Long vehicleBookingHdrId);

	List<VehicleBookingHdr> findAllByVehicleNumberOrderByVehicleBookingHdrIdDesc(String vehicleNumber);

	List<VehicleBookingHdr> findByVehicleBookingDate(LocalDate date);

}