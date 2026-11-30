package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.OrderSequence;
import com.rytways.model.SequenceNoForWeighBridge;

@Repository
public interface SequenceNoForWeighBridgeRepo extends JpaRepository<SequenceNoForWeighBridge, String>{

	Optional<SequenceNoForWeighBridge> findByFinancialYear(String yearStr);

}
