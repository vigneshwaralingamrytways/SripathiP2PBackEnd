package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.VoucherTypeMaster;
import com.rytways.repository.VoucherTypeMasterRepo;

@Service
public class VoucherTypeMasterService {

	@Autowired
	VoucherTypeMasterRepo voucherTypeMasterRepo;

	public List<VoucherTypeMaster> getAll() {

		return voucherTypeMasterRepo.findAll();
	}

	public VoucherTypeMaster createVoucer(VoucherTypeMaster voucherTypeMaster) {
		voucherTypeMaster.setIsActive("ACTIVE");
		return voucherTypeMasterRepo.save(voucherTypeMaster);

	}

	public VoucherTypeMaster update(VoucherTypeMaster voucherTypeMaster) {
		VoucherTypeMaster existing = voucherTypeMasterRepo.findById(voucherTypeMaster.getId()).orElseThrow(
				() -> new RuntimeException("Voucher Type not found with id: " + voucherTypeMaster.getId()));
		existing.setUnit(voucherTypeMaster.getUnit());
		existing.setVoucherType(voucherTypeMaster.getVoucherType());
		if (voucherTypeMaster.getIsActive() != null) {
			existing.setIsActive(voucherTypeMaster.getIsActive());
		}
		return voucherTypeMasterRepo.save(existing);
	}

	public String deleete(Long id) {
		voucherTypeMasterRepo.deleteById(id);
		return " Voucer is deleted:" + id;
	}

	public List<VoucherTypeMaster> findbYUnit(String unit) {
		return voucherTypeMasterRepo.findByUnit(unit);
	}

}
