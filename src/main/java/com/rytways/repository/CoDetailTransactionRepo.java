package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.CoDetailTransaction;

@Repository
public interface CoDetailTransactionRepo extends JpaRepository<CoDetailTransaction, Long>,JpaSpecificationExecutor<CoDetailTransaction>{

	List<CoDetailTransaction> findByIsCancelled(boolean cancelled);

}
