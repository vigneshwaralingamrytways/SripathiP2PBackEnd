package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.BankDetailMaster;

@Repository
public interface BankDetailMasterRepo
		extends JpaRepository<BankDetailMaster, Long>, JpaSpecificationExecutor<BankDetailMaster> {

	boolean existsByBankNameAndAccountNoAndIdNot(String bankName, String accountNo, Long id);

}
