package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rytways.model.CustomerMonthlyCreditNote;

public interface CustomerMonthlyCreditNoteRepo extends JpaRepository<CustomerMonthlyCreditNote, Long> {

	boolean existsByCustomerIdAndDealerIdAndMonthAndYear(Long customerId, Long dealerId, int month, int year);

	void deleteByCustomerIdAndDealerIdAndMonthAndYear(Long customerId, Long dealerId, int month, int year);

	void deleteByMonthAndYear(int month, int year);

	@Query("select c.id from CustomerMonthlyCreditNote c " + "where c.month = :month and c.year = :year")
	List<Long> findIdsByMonthAndYear(@Param("month") int month, @Param("year") int year);
}
