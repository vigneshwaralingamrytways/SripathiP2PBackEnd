package com.rytways.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ManageUnitLedger;
import com.rytways.repository.ManageUnitLedgerRepo;

@Service
public class ManageUnitLedgerService {

	@Autowired
	private ManageUnitLedgerRepo mnageUnitLedgerRepo;

	public List<ManageUnitLedger> getAll() {
		return mnageUnitLedgerRepo.findAll();
	}

	public ManageUnitLedger Create(ManageUnitLedger manageUnitLedger) {
		return mnageUnitLedgerRepo.save(manageUnitLedger);
	}

	public ManageUnitLedger update(Long id, ManageUnitLedger data) {
		if (mnageUnitLedgerRepo.existsById(id)) {
			data.setId(id);
			return mnageUnitLedgerRepo.save(data);
		}
		return null;
	}

	public String delete(Long id) {
		if (mnageUnitLedgerRepo.existsById(id)) {
			mnageUnitLedgerRepo.deleteById(id);
			return "Id is deleted succus" + id;
		}
		return "Id is deleted failed" + id;

	}

	public List<LoadOptionsDto> findByVoucherId(Long voucherId) {
		return mnageUnitLedgerRepo.findByVoucherId(voucherId).stream()
				.map(item -> new LoadOptionsDto(item.getId(), item.getSalesLedgerName())).collect(Collectors.toList());
	}

}
