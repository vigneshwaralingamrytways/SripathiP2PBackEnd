package com.rytways.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.DiscountTypeMaster;
import com.rytways.repository.DiscountTypeMasterRepo;
import com.rytways.specifications.DiscountTypeMasterSpecification;

@Service
public class DiscountTypeMasterService {

	@Autowired
	private DiscountTypeMasterRepo discountTypeMasterRepo;

	public List<DiscountTypeMaster> loadDiscountType() {
		return discountTypeMasterRepo.findAll();
	}

	public DiscountTypeMaster createDiscountType(DiscountTypeMaster discountTypeMaster) {
		return discountTypeMasterRepo.save(discountTypeMaster);
	}

	public List<DiscountTypeMaster> searchDiscountType(@RequestBody DiscountTypeMaster discountTypeMaster) {
		List<Specification<DiscountTypeMaster>> specs = new ArrayList<>();

		if (discountTypeMaster.getDiscountType() != null && !discountTypeMaster.getDiscountType().trim().isEmpty()) {
			specs.add(DiscountTypeMasterSpecification.discountType(discountTypeMaster.getDiscountType()));
		}

		Specification<DiscountTypeMaster> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return discountTypeMasterRepo.findAll(combinedSpec);

	}

	public List<LoadOptionsDto> loadDiscountTypeDTO() {
		// TODO Auto-generated method stub
		return discountTypeMasterRepo.findAll().stream()
				.map(p->new LoadOptionsDto(p.getDiscountTypeId(),p.getDiscountType()))
				.collect(Collectors.toList());
	}
}
