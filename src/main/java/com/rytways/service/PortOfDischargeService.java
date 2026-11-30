package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.PortOfDischarge;
import com.rytways.repository.PortOfDischargeRepo;
import com.rytways.specifications.PortOfDischargeSpec;

@Service
public class PortOfDischargeService {

	@Autowired
	private PortOfDischargeRepo portOfDischargeRepo;

	public PortOfDischarge create(PortOfDischarge portOfDischarge) {

		return portOfDischargeRepo.save(portOfDischarge);
	}

	public List<PortOfDischarge> getAllPortOfDischarge() {

		return portOfDischargeRepo.findAll();
	}

	public List<PortOfDischarge> searchPortOfDischarge(PortOfDischarge portOfDischargeMaster) {

		Sort sort = Sort.by(Sort.Direction.DESC, "id");

		Specification<PortOfDischarge> spec1 = PortOfDischargeSpec.portOfDischargeLike(portOfDischargeMaster.getPortOfDischarge());

		Specification<PortOfDischarge> spec = Specification.where(spec1);

		List<PortOfDischarge> portOfDischargeSearch = portOfDischargeRepo.findAll(spec, sort);

		return portOfDischargeSearch;
	}
}