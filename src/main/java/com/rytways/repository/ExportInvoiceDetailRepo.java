package com.rytways.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.ExportInvoiceDetail;

@Repository
public interface ExportInvoiceDetailRepo
		extends JpaRepository<ExportInvoiceDetail, Long>, JpaSpecificationExecutor<ExportInvoiceDetail> {

	List<ExportInvoiceDetail> findByExportInvoiceHdr_ExportInvoiceHdrIdIn(List<Long> exportInvoiceHdrIds);

	List<ExportInvoiceDetail> findByExportInvoiceHdr_ExportInvoiceHdrIdAndPackingQtyGreaterThan(Long exportInvoiceHdrId,
			BigDecimal zero);

}
