package com.rytways.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.DeliveryNoteDetail;

@Repository
public interface DeliveryNoteDetailRepo
		extends JpaRepository<DeliveryNoteDetail, Long>, JpaSpecificationExecutor<DeliveryNoteDetail> {

	@Query("SELECT COALESCE(SUM(cd.invoicedQty), 0) " + "FROM DeliveryNoteDetail cd " + "WHERE cd.rowId = :rowId")
	BigDecimal sumInvoicedQtyByRowId(Long rowId);

	List<DeliveryNoteDetail> findByRowId(Long rowId);

	List<DeliveryNoteDetail> findByRowIdIn(List<Long> map);

//	@Query("SELECT dnd FROM DeliveryNoteDetail dnd "
//			+ "JOIN dnd.deliveryNoteHdr dnh On dnh.deliveryNoteHdrId = dnd.deliveryNoteHdrId"
//			+ "WHERE dnh.proformaInvoiceHdrId = :proformaInvoiceHdrId")
	List<DeliveryNoteDetail> findByDeliveryNoteHdrProformaInvoiceHdrId(Long proformaInvoiceHdrId);

	@Query("SELECT COALESCE(SUM(d.invoicedQty),0) FROM DeliveryNoteDetail d WHERE d.rowId = :coDetailId")
	BigDecimal getTotalDispatchedQty(Long coDetailId);

	List<DeliveryNoteDetail> findByDeliveryNoteHdr_DeliveryNoteHdrIdIn(List<Long> collect);

}
