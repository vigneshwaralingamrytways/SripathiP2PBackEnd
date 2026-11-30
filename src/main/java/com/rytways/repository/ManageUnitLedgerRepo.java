package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rytways.model.ManageUnitLedger;

public interface ManageUnitLedgerRepo extends JpaRepository<ManageUnitLedger, Long> {

	List<ManageUnitLedger> findByVoucherId(Long voucherId);

}