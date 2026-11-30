package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.DispatchStatusMaster;
import com.rytways.service.DispatchStatusMasterService;

@RestController
@RequestMapping("/dispatchStatus")
public class DispatchStatusMasterController {
	@Autowired
	private DispatchStatusMasterService dispatchStatusMasterService;
	@GetMapping("/loadOption")
	public List<DispatchStatusMaster> getStatus() {
		 return dispatchStatusMasterService.loadOptions();
	}

}
