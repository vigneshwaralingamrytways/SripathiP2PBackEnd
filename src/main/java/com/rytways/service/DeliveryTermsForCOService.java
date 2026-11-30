package com.rytways.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.DeliveryTermsForCO;
import com.rytways.repository.DeliveryTermsForCORepo;
import com.rytways.specifications.DeliveryTermsForCoSpecification;

@Service
public class DeliveryTermsForCOService {

	@Autowired
	private DeliveryTermsForCORepo deliveryTermsForCORepo;

	public List<LoadOptionsStringDto> getDeliveryTermsByOrderType(String orderType) {
		return deliveryTermsForCORepo.findByOrderType(orderType).stream()
				.map(terms -> new LoadOptionsStringDto(terms.getDeliveryTerms(),terms.getDeliveryTerms()))
				.collect(Collectors.toList());
	}

	public List<DeliveryTermsForCO> loadInitialData() {
		return deliveryTermsForCORepo.findAll();
	}

	public DeliveryTermsForCO createDeliveryTerms(DeliveryTermsForCO deliveryTermsForCO) {
		return deliveryTermsForCORepo.save(deliveryTermsForCO);
	}

	public List<DeliveryTermsForCO> searchDeliveryTerms(DeliveryTermsForCO deliveryTermsForCO) {
		List<Specification<DeliveryTermsForCO>> specs = new ArrayList<>();
		
		if (deliveryTermsForCO.getDeliveryTerms() != null && !deliveryTermsForCO.getDeliveryTerms().isEmpty()) {
			specs.add(DeliveryTermsForCoSpecification.deliveryTerms(deliveryTermsForCO.getDeliveryTerms()));
		}
		if (deliveryTermsForCO.getOrderType() != null && !deliveryTermsForCO.getOrderType().trim().isEmpty()) {
			specs.add(DeliveryTermsForCoSpecification.orderType(deliveryTermsForCO.getOrderType()));
		}

		Specification<DeliveryTermsForCO> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return deliveryTermsForCORepo.findAll(combinedSpec);
	}
}
