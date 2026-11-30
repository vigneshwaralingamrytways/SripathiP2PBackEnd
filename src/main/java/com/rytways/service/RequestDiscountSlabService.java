package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.RequestDiscountDetail;
import com.rytways.model.RequestDiscountSlab;
import com.rytways.repository.RequestDiscountDetailRepo;
import com.rytways.repository.RequestDiscountSlabRepo;

@Service
public class RequestDiscountSlabService {

	@Autowired
	private RequestDiscountSlabRepo requestDiscountSlabRepo;

	@Autowired
	private RequestDiscountDetailRepo requestDiscountDetailRepo;

	public RequestDiscountSlab create(RequestDiscountSlab requestDiscountSlab) {

		RequestDiscountDetail reqDetail = requestDiscountDetailRepo
				.findById(requestDiscountSlab.getRequestDiscountDetailId())
				.orElseThrow(() -> new IllegalArgumentException("Request Discount Detail Id Not Found"));

		requestDiscountSlab = requestDiscountSlabRepo.save(requestDiscountSlab);
		requestDiscountSlab.setRequestDiscountDetail(reqDetail);
		return requestDiscountSlab;
	}

	public List<RequestDiscountSlab> findByRequestDiscountDetailId(Long requestDiscountDetailId) {
		return requestDiscountSlabRepo.findByRequestDiscountDetailId(requestDiscountDetailId);
	}

	public String delete(RequestDiscountSlab requestDiscountSlab) {

		RequestDiscountSlab slab = requestDiscountSlabRepo.findById(requestDiscountSlab.getId())
				.orElseThrow(() -> new IllegalArgumentException("Slab Id Not Found"));
 
		slab.setRequestDiscountDetail(null);
		requestDiscountSlabRepo.delete(slab);
		return "Slab Deleted Successfully";
	}
}
