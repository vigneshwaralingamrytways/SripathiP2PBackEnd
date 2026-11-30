package com.rytways.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ProductGroupMaster;
import com.rytways.repository.ProductGroupMasterRepo;
import com.rytways.specifications.ProductGroupMasterSpecification;

@Service
public class ProductGroupMasterService {

	@Autowired
	private ProductGroupMasterRepo productGroupMasterRepo;

	public ProductGroupMaster createNewProductGroup(ProductGroupMaster productGroupMaster) {
		return productGroupMasterRepo.save(productGroupMaster);
	}

	public List<LoadOptionsDto> getAllProductGroupsDTO() {
		return productGroupMasterRepo.findAll().stream().map(p -> new LoadOptionsDto(p.getId(), p.getGroupName()))
				.collect(Collectors.toList());
	}

	public List<ProductGroupMaster> getAllProductGroups() {
		return productGroupMasterRepo.findAll();
	}

	public List<ProductGroupMaster> search(ProductGroupMaster productGroupMaster) {
		List<Specification<ProductGroupMaster>> specs = new ArrayList<>();

		if (productGroupMaster.getGroupName() != null && productGroupMaster.getGroupName() != "") {
			specs.add(ProductGroupMasterSpecification.groupName(productGroupMaster.getGroupName()));
		}

		Specification<ProductGroupMaster> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return productGroupMasterRepo.findAll(combinedSpec);
	}
}
