package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.model.ExportInvoiceHdr;

@Repository
public interface ExportInvoiceHdrRepo
		extends JpaRepository<ExportInvoiceHdr, Long>, JpaSpecificationExecutor<ExportInvoiceHdr> {

	List<ExportInvoiceHdr> findByExportInvoiceStatusIdNot(long l);

	List<ExportInvoiceHdr> findByInvoiceDateBetweenOrderByExportInvoiceHdrIdDesc(LocalDate lastMonth, LocalDate today);

	@Query("SELECT DISTINCT h " + "FROM ExportInvoiceHdr h " + "JOIN h.exportInvoiceDetails d "
			+ "WHERE COALESCE(d.invoicedQty, 0) > 0 " + "AND COALESCE(d.packingQty, 0) > 0"
			+ " AND h.cfaStockStatus IS NULL")
	List<ExportInvoiceHdr> findPartialDispatchInvoices();

	List<ExportInvoiceHdr> findByCfaStockApproval(boolean cfaStockApproval);

}
