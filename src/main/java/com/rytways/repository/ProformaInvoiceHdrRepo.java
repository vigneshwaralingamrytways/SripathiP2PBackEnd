package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ProformaInvoiceHdr;
import com.rytways.model.RfqHdr;

@Repository
public interface ProformaInvoiceHdrRepo
		extends JpaRepository<ProformaInvoiceHdr, Long>, JpaSpecificationExecutor<ProformaInvoiceHdr> {

	@Query("select distinct new com.rytways.dto.LoadOptionsDto(h.proformaInvoiceHdrId, h.proformaNo) "
			+ "from ProformaInvoiceHdr h "
			+ "where h.exportInvoiceStatusId = :exportInvoiceStatusId ")
	List<LoadOptionsDto> findLoadOptions(@Param("exportInvoiceStatusId") Long exportInvoiceStatusId);

	List<ProformaInvoiceHdr> findByProformaDateBetweenOrderByProformaInvoiceHdrIdDesc(LocalDate oneMonthAgo,
			LocalDate today);

	Optional<ProformaInvoiceHdr> findByRfqHdrId(Long rfqHdrId);

}
