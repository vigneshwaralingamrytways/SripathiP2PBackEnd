package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.PortOfLoading;
import com.rytways.repository.PortOfLoadingRepo;
import com.rytways.specifications.PortOfLoadingSpec;

@Service
public class PortOfLoadingService {
	@Autowired
	private PortOfLoadingRepo portOfLoadingRepo;

	public PortOfLoading create(PortOfLoading PortOfLoading) {
		return portOfLoadingRepo.save(PortOfLoading);

	}

	public List<PortOfLoading> getAllPortOfLoadings() {
		return portOfLoadingRepo.findAll();
	}
	public List<PortOfLoading> searchPortOfLoading(
			PortOfLoading portOfLoadingMaster) {

	    Sort sort = Sort.by(Sort.Direction.DESC, "id");

	    Specification<PortOfLoading> spec1 =
	            PortOfLoadingSpec.portOfLoadingLike(
	                    portOfLoadingMaster.getPortOfLoading()
	            );

	    Specification<PortOfLoading> spec = Specification.where(spec1);

	    List<PortOfLoading> portOfLoadingSearch =
	            portOfLoadingRepo.findAll(spec, sort);

	    return portOfLoadingSearch;
	}

}
