package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.RfqHdr;

@Repository
public interface RfqHdrRepo extends JpaRepository<RfqHdr, Long>, JpaSpecificationExecutor<RfqHdr> {

	@Query("select distinct new com.rytways.dto.LoadOptionsDto(h.rfqHdrId, h.rfqNo) " + "from RfqHdr h "
			+ "where h.exportInvoiceStatusId = :exportInvoiceStatusId ")
	List<LoadOptionsDto> findLoadOptions(@Param("exportInvoiceStatusId") Long exportInvoiceStatusId);

	List<RfqHdr> findByExportInvoiceStatusId(long l);

	List<RfqHdr> findByRfqDateBetweenOrderByRfqHdrIdDesc(LocalDate oneMonthAgo, LocalDate today);

}
