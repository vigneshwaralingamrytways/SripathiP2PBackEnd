package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import com.rytways.model.DispatchOrderDetails;
import com.rytways.model.DispatchOrderHdr;

@Repository
public interface DispatchOrderDetailsRepo extends JpaRepository<DispatchOrderDetails, Long> , JpaSpecificationExecutor<DispatchOrderDetails> {
}