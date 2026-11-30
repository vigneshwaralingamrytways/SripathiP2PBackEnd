package com.rytways.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.PaymentTermsForCO;
import com.rytways.repository.PaymentTermsForCORepo;
import com.rytways.specifications.PaymentTermsForCoSpecification;

@Service
public class PaymentTermsForCOService {

	@Autowired
	private PaymentTermsForCORepo paymentTermsForCORepo;
	
//	@Autowired
//	private ProductGroupMasterRepo productGroupMasterRepo;

	public List<PaymentTermsForCO> getPaymentTermsByOrderType(String orderType) {
//		return paymentTermsForCORepo.findByProductCategoryId(productCategoryId);
		return paymentTermsForCORepo.findByOrderType(orderType);
	}

	public PaymentTermsForCO createNewPaymentTermsForCO(PaymentTermsForCO paymentTermsForCO) {
		paymentTermsForCO = paymentTermsForCORepo.save(paymentTermsForCO);
//		Optional<ProductGroupMaster> product = productGroupMasterRepo.findById(paymentTermsForCO.getProductCategoryId());
//		if(product.isPresent())
//			paymentTermsForCO.setProductGroupMaster(product.get());
		return paymentTermsForCO;
	}

	public List<LoadOptionsStringDto> getAllPaymentTerms() {
		return paymentTermsForCORepo.findAll().stream()
				.map(getPaymentTerms->getPaymentTerms.getPaymentTerms())
				.distinct()
				.map(paymentTerm->new LoadOptionsStringDto(paymentTerm,paymentTerm))
				.collect(Collectors.toList());
	}

	public List<PaymentTermsForCO> searchPaymentTerms(PaymentTermsForCO paymentTermsForCO) {

		List<Specification<PaymentTermsForCO>> specs = new ArrayList<>();

//		if (paymentTermsForCO.getProductCategoryId() != null && paymentTermsForCO.getProductCategoryId() > 0) {
//			specs.add(PaymentTermsForCoSpecification.productCategoryId(paymentTermsForCO.getProductCategoryId()));
//		}
		if (paymentTermsForCO.getPaymentTerms() != null && !paymentTermsForCO.getPaymentTerms().trim().isEmpty()) {
			specs.add(PaymentTermsForCoSpecification.paymentTerms(paymentTermsForCO.getPaymentTerms()));
		}
		if (paymentTermsForCO.getOrderType() != null && !paymentTermsForCO.getOrderType().trim().isEmpty()) {
			specs.add(PaymentTermsForCoSpecification.orderType(paymentTermsForCO.getOrderType()));
		}

		Specification<PaymentTermsForCO> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return paymentTermsForCORepo.findAll(combinedSpec);
	}

	public List<PaymentTermsForCO> loadInitialData() {
		return paymentTermsForCORepo.findAll();
	}
}
