package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.CustomerMonthlyCreditNoteDiscountDetail;

@Repository
public interface CustomerMonthlyCreditNoteDiscountDetailRepo
		extends JpaRepository<CustomerMonthlyCreditNoteDiscountDetail, Long> {

	void deleteByCustomerMonthlyCreditNote_IdIn(List<Long> ids);

}
