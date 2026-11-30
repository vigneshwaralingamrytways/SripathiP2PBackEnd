package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.RequestDiscountGsmTransaction;

@Repository
public interface RequestDiscountGsmTransactionRepo extends JpaRepository<RequestDiscountGsmTransaction, Long>{

	List<RequestDiscountGsmTransaction> findByRequestDiscountDetailTransactionId(Long requestDiscountDetailTransactionId);

}
