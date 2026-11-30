package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.RequestDiscountDetailTransaction;

@Repository
public interface RequestDiscountDetailTransactionRepo extends JpaRepository<RequestDiscountDetailTransaction, Long> {

	List<RequestDiscountDetailTransaction> findByRequestDiscountTransactionId(Long requestDiscountTransactionId);

	RequestDiscountDetailTransaction findByRequestDiscountTransactionIdAndVersion(Long requestDiscountTransactionId,
			int version);

	List<RequestDiscountDetailTransaction> findByRequestDiscountTransactionIdInOrderByVersionDesc(List<Long> requestDiscountTransactionId);

	List<RequestDiscountDetailTransaction> findByRequestDiscountTransactionIdOrderByVersionDesc(
			Long requestDiscountTransactionId);

	List<RequestDiscountDetailTransaction> findByRequestDiscountHeaderTransaction_RequestDiscountId(
			Long requestDiscountId);


}
