package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.InvoiceMenuData;
import com.rytways.model.InvoiceMenuDataBackups;
@Repository
public interface InvoiceMenuDataBackupsRepo extends JpaRepository<InvoiceMenuDataBackups,Long>{
	List<InvoiceMenuDataBackups> findByReferenceIdAndReferenceType(Long rfqDetId, String string);

	@Modifying
	@Transactional
	void deleteByReferenceIdInAndReferenceType(List<Long> referenceIds, String referenceType);
	
	@Modifying
	@Transactional
	void deleteByReferenceIdAndReferenceType(Long referenceId, String referenceType);

	@Query("SELECT d FROM InvoiceMenuDataBackups d " + "JOIN FETCH d.invoiceMenu m "
			+ "WHERE d.referenceType = :referenceType " + "AND d.referenceId IN :referenceIds "
			+ "AND m.showRfq = 'Yes' " + "ORDER BY m.orderNumber ASC")
	List<InvoiceMenuDataBackups> findRfqPriceWorkingData(String referenceType, List<Long> referenceIds);

}
