package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.ProformaInvoiceDetail;
import com.rytways.model.RfqHdr;

@Repository
public interface ProformaInvoiceDetailRepo extends JpaRepository<ProformaInvoiceDetail,Long>{

	List<ProformaInvoiceDetail> findByProformaInvoiceHdrId(Long id);

	@Modifying
	@Transactional
	@Query(value = "delete from proforma_invoice_detail where proforma_invoice_hdr_id = :proformaInvoiceHdrId", nativeQuery = true)
	void deleteByProformaInvoiceHdrIdId(@Param("proformaInvoiceHdrId") Long proformaInvoiceHdrId);

	Optional<ProformaInvoiceDetail> findByProformaInvoiceHdrIdAndRfqDetId(Long proformaInvoiceHdrId, Long incomingRfqDetId);
	@Modifying
	@Transactional
	void deleteByProformaInvoiceHdrIdAndRfqDetIdNotIn(Long proformaInvoiceHdrId, List<Long> currentSavedRfqDetIds);
	
	
}
