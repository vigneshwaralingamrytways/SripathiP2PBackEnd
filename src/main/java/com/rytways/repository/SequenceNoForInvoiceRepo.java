package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.SequenceNoForInvoice;

@Repository
public interface SequenceNoForInvoiceRepo extends JpaRepository<SequenceNoForInvoice, String> {

//	Optional<SequenceNoForInvoice> findByFinancialYearAndMonth(String yearStr, String monthStr);

//	Optional<SequenceNoForInvoice> findByFinancialYearAndMonthAndCompanyId(String year, String month, int companyId);

//	Optional<SequenceNoForInvoice> findByFinancialYearAndMonthAndCompanyIdAndProductCategoryId(String yearStr,
//			String monthStr, int companyId, Long productCategoryId);

	Optional<SequenceNoForInvoice> findByFinancialYearAndCompanyIdAndUnitGroup(String financialYear, int companyId,
			String unitGroup);
	Optional<SequenceNoForInvoice> findByFinancialYearAndCompanyIdAndUnitGroupAndIsNoteBook(String financialYear, int companyId,
			String unitGroup,String isNoteBook);

//	@Lock(LockModeType.PESSIMISTIC_WRITE)
//	@Query("SELECT s FROM SequenceNoForInvoice s WHERE s.financialYear = :year AND s.month = :month AND s.companyId = :companyId")
//	Optional<SequenceNoForInvoice> findForUpdate(String year, String month, int companyId);

}
