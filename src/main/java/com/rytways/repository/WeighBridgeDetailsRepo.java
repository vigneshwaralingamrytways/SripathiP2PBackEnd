package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.WeighBridgeDetails;

@Repository
public interface WeighBridgeDetailsRepo
		extends JpaRepository<WeighBridgeDetails, Long>, JpaSpecificationExecutor<WeighBridgeDetails> {

}
