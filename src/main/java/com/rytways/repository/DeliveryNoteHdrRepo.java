package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.DeliveryNoteHdr;

@Repository
public interface DeliveryNoteHdrRepo
		extends JpaRepository<DeliveryNoteHdr, Long>, JpaSpecificationExecutor<DeliveryNoteHdr> {

	@Query("select distinct new com.rytways.dto.LoadOptionsDto(h.deliveryNoteHdrId, h.deliveryNoteNo) "
			+ "from DeliveryNoteHdr h " + "join h.deliveryNoteDetails d "
			+ "where h.exportInvoiceStatusId = :exportInvoiceStatusId ")
	List<LoadOptionsDto> findLoadOptions(@Param("exportInvoiceStatusId") Long exportInvoiceStatusId);

	@Query("SELECT d.deliveryNoteHdrId FROM DeliveryNoteHdr d "
			+ "WHERE d.proformaInvoiceHdrId = :proformaInvoiceHdrId "
			+ "AND d.exportInvoiceStatusId = :exportInvoiceStatusId")
	List<Long> findDeliveryNoteHdrIdByProformaInvoiceHdrIdAndExportInvoiceStatusId(
			@Param("proformaInvoiceHdrId") Long proformaInvoiceHdrId,
			@Param("exportInvoiceStatusId") Long exportInvoiceStatusId);

	List<DeliveryNoteHdr> findByDeliveryDateBetweenOrderByDeliveryNoteHdrIdDesc(LocalDate oneMonthAgo, LocalDate today);

}
