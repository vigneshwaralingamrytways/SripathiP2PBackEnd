package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.BankDetailMaster;
import com.rytways.repository.BankDetailMasterRepo;
import com.rytways.specifications.BankDetailMasterSpecification;

@Service
public class BankDetailMasterService {

	@Autowired
	private BankDetailMasterRepo bankRepo;

	public BankDetailMaster createBankDetail(BankDetailMaster bankDetail) {

		boolean exists = bankRepo.existsByBankNameAndAccountNoAndIdNot(bankDetail.getBankName(),
				bankDetail.getAccountNo(), bankDetail.getId() == null ? 0L : bankDetail.getId());

		if (exists) {
			throw new RuntimeException(
					"Account No: " + bankDetail.getAccountNo() + " already exists in " + bankDetail.getBankName());
		}

		return bankRepo.save(bankDetail);
	}

	public List<BankDetailMaster> getAllBankDetails() {
		return bankRepo.findAll();
	}

	public List<BankDetailMaster> searchBankDetails(BankDetailMaster req) {
		Specification<BankDetailMaster> spec = Specification
				.where(BankDetailMasterSpecification.bankName(req.getBankName()))
				.and(BankDetailMasterSpecification.address(req.getAddress()))
				.and(BankDetailMasterSpecification.accountNo(req.getAccountNo()))
				.and(BankDetailMasterSpecification.ifscCode(req.getIfscCode()))
				.and(BankDetailMasterSpecification.swiftCode(req.getSwiftCode()));

		return bankRepo.findAll(spec);
	}
}
