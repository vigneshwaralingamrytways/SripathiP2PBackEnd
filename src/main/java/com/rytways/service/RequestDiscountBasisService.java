package com.rytways.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.repository.RequestDiscountBasisRepo;

@Service
public class RequestDiscountBasisService {

	@Autowired
	private RequestDiscountBasisRepo requestDiscountBasisRepo;

	public List<LoadOptionsDto> loadDTO() {
		return requestDiscountBasisRepo.findAll().stream()
				.map(p->new LoadOptionsDto(p.getId(),p.getDiscountBasis()))
				.collect(Collectors.toList());
	}
}
