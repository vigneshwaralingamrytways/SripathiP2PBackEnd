package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.RequestDiscountSlabTransaction;

@Repository
public interface RequestDiscountSlabTransactionRepo extends JpaRepository<RequestDiscountSlabTransaction, Long>{

	List<RequestDiscountSlabTransaction> findByRequestDiscountDetailTransactionId(Long requestDiscountDetailTransactionId);

}
