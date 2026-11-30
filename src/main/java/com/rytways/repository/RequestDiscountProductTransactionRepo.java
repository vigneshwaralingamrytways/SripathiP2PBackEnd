package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.RequestDiscountProductTransaction;

@Repository
public interface RequestDiscountProductTransactionRepo extends JpaRepository<RequestDiscountProductTransaction, Long> {

	List<RequestDiscountProductTransaction> findByRequestDiscountDetailTransactionId(
			Long requestDiscountDetailTransactionId);

}
