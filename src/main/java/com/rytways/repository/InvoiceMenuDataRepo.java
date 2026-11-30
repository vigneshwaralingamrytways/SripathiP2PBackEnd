package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.InvoiceMenuData;

@Repository
public interface InvoiceMenuDataRepo extends JpaRepository<InvoiceMenuData, Long> {

	List<InvoiceMenuData> findByReferenceIdAndReferenceType(Long rfqDetId, String string);

	@Modifying
	@Transactional
	void deleteByReferenceIdInAndReferenceType(List<Long> referenceIds, String referenceType);
	
	@Modifying
	@Transactional
	void deleteByReferenceIdAndReferenceType(Long referenceId, String referenceType);

	@Query("SELECT d FROM InvoiceMenuData d " + "JOIN FETCH d.invoiceMenu m "
			+ "WHERE d.referenceType = :referenceType " + "AND d.referenceId IN :referenceIds "
			+ "AND m.showRfq = 'Yes' " + "ORDER BY m.orderNumber ASC")
	List<InvoiceMenuData> findRfqPriceWorkingData(String referenceType, List<Long> referenceIds);

}
