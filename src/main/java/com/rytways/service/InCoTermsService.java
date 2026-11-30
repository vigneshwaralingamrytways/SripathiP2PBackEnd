package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.IncoTermsMaster;
import com.rytways.repository.IncoTermsRepo;
import com.rytways.specifications.IncoTermsSpec;

@Service
public class InCoTermsService {

	@Autowired
	private IncoTermsRepo incoTermsRepo;

	public List<IncoTermsMaster> getAll() {
		return incoTermsRepo.findAll();
	}

	public IncoTermsMaster createInCoTerms(IncoTermsMaster incoTermsMaster) {
		return incoTermsRepo.save(incoTermsMaster);
	}

	public List<IncoTermsMaster> searchInCo(IncoTermsMaster incoTermsMaster) {

		Sort sort = Sort.by(Sort.Direction.DESC, "id");

		Specification<IncoTermsMaster> spec1 = IncoTermsSpec.incoTermsLike(incoTermsMaster.getIncoTerms());

		Specification<IncoTermsMaster> spec = Specification.where(spec1);

		return incoTermsRepo.findAll(spec, sort);
	}

}
