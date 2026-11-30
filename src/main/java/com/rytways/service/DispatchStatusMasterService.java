package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.DispatchStatusMaster;
import com.rytways.repository.DispatchStatusMasterRepo;

@Service
public class DispatchStatusMasterService {
	@Autowired
	private DispatchStatusMasterRepo dispatchStatusMasterRepo;

	public List<DispatchStatusMaster> loadOptions() {
		return dispatchStatusMasterRepo.findAll();
	}
}
