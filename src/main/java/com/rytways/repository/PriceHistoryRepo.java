package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.PriceHistory;

@Repository
public interface PriceHistoryRepo extends JpaRepository<PriceHistory, Long>, JpaSpecificationExecutor<PriceHistory>{

	Optional<PriceHistory> findTopByNewItemIdOrderByRevisedAtDesc(long priceItemId);

	List<PriceHistory> findByGroupId(Long groupId);

	List<PriceHistory> findByNewItemId(Long newItemId);
		
	
}
