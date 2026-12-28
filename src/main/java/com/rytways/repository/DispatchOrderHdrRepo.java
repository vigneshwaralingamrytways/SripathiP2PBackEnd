package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.DispatchOrderHdr;

@Repository
public interface DispatchOrderHdrRepo
		extends JpaRepository<DispatchOrderHdr, Long>, JpaSpecificationExecutor<DispatchOrderHdr> {

	@Query("SELECT d FROM DispatchOrderHdr d WHERE d.dispatchStatusId NOT IN (100,200,300,400) ORDER BY d.dispatchOrderHdrId DESC")
	List<DispatchOrderHdr> findAllOrdersDesc();

	@Query("SELECT d FROM DispatchOrderHdr d WHERE d.dispatchStatusId IN (:ids) ORDER BY d.dispatchOrderHdrId DESC")
	List<DispatchOrderHdr> findAllByStatusDesc(@Param("ids") List<Long> ids);

	@Query("SELECT d FROM DispatchOrderHdr d WHERE d.dispatchStatusId IN (6) AND d.isDetailSaved = 'Yes'"
			+ " AND d.isVehicleBooked = 'Yes' AND d.isInvoiced = 'No' AND d.isLoaded ='Yes'  ORDER BY d.dispatchOrderHdrId DESC")
	List<DispatchOrderHdr> findAllForDoInvoiceDesc();

	@Query("SELECT d FROM DispatchOrderHdr d  where d.dispatchStatusId != 6 AND d.isInvoiced='No' ORDER BY d.dispatchOrderHdrId DESC")
	List<DispatchOrderHdr> findAllForDoOrdersDesc();

	@Query("SELECT d FROM DispatchOrderHdr d  where d.dispatchStatusId = 6 ORDER BY d.dispatchOrderHdrId DESC")
	List<DispatchOrderHdr> findAllForDoInvoiceOrdersDesc();

	List<DispatchOrderHdr> findByIsVehicleBookedNot(String isVehicleBooked);
//	@Query("SELECT d FROM DispatchOrderHdr d  where d.isVehicleBooked = 'No'  AND d.dispatchStatus.dispatchStatusId = 1 ORDER BY d.dispatchOrderHdrId DESC")
//	List<DispatchOrderHdr> findAllByIsVehicleBookedDesc();

	@Query("SELECT DISTINCT d FROM DispatchOrderHdr d " + "JOIN d.dispatchOrderDetails det "
			+ "JOIN det.dispatchOrderLoadPosition lp " + "WHERE d.isVehicleBooked = 'No' "
			+ "AND d.dispatchStatus.dispatchStatusId = 1 " + "AND lp.doQty > 0 " + "ORDER BY d.dispatchOrderHdrId DESC")
	List<DispatchOrderHdr> findAllByIsVehicleBookedDesc();

	@Query("SELECT DISTINCT d FROM DispatchOrderHdr d " + "JOIN d.dispatchOrderDetails det "
			+ "JOIN det.dispatchOrderLoadPosition lp " + "WHERE d.isVehicleBooked = 'No' "
			+ "AND d.dispatchStatus.dispatchStatusId = 1 " + "AND lp.doQty > 0 " + "AND d.unit IN (:units) "
			+ "ORDER BY d.dispatchOrderHdrId DESC")
	List<DispatchOrderHdr> findAllByIsVehicleBookedAndUnitsDesc(@Param("units") List<String> units);

	List<DispatchOrderHdr> findByDispatchDate(LocalDate date);
}
