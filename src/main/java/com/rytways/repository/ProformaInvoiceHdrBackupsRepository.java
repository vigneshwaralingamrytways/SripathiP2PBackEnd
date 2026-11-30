package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.ProformaInvoiceHdrBackups;
import com.rytways.model.RfqHdrBackups;

@Repository
public interface ProformaInvoiceHdrBackupsRepository extends JpaRepository<ProformaInvoiceHdrBackups, Long> {
//	@Query("SELECT b FROM ProformaInvoiceHdrBackups b " + "WHERE b.proformaInvoiceHdrId = :id ORDER BY b.version DESC LIMIT 1")
//	Optional<ProformaInvoiceHdrBackups> findLatestByProformaInvoiceHdrId(@Param("id") Long id);
	

	@Query(value = "SELECT * FROM proforma_invoice_hdr_backups " + "WHERE rfq_hdr_id = :rfqHdrId "
			+ "ORDER BY version DESC LIMIT 1", nativeQuery = true)
	Optional<ProformaInvoiceHdrBackups> findLatestBackupsByRfqHdrId(@Param("rfqHdrId") Long rfqHdrId);

	@Query(value = "SELECT * FROM proforma_invoice_hdr_backups "
			+ "WHERE proforma_invoice_hdr_id = :proformaInvoiceHdrId "
			+ "ORDER BY version DESC LIMIT 1", nativeQuery = true)
	Optional<ProformaInvoiceHdrBackups> findLatestBackupsByProformaInvoiceHdrId(
			@Param("proformaInvoiceHdrId") Long proformaInvoiceHdrId);

	Optional<ProformaInvoiceHdrBackups> findFirstByProformaInvoiceHdrIdOrderByVersionDesc(Long proformaInvoiceHdrId);

}
