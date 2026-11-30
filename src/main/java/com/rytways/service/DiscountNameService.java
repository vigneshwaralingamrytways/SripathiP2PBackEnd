package com.rytways.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.DiscountNameMaster;
import com.rytways.repository.DiscountNameRepo;

@Service
public class DiscountNameService {

	@Autowired
	private DiscountNameRepo discountNameRepo;

	public List<LoadOptionsStringDto> getAllDiscountName() {
		return discountNameRepo.findAll().stream()
				.map(p->new LoadOptionsStringDto(p.getDiscountName(),p.getDiscountName()))
				.collect(Collectors.toList());
	}

	public DiscountNameMaster create(DiscountNameMaster discountNameMaster) {
		return discountNameRepo.save(discountNameMaster);
	}
}
