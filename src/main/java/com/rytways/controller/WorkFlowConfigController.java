package com.rytways.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ComplaintWorkFlowDetail;
import com.rytways.service.WorkFlowConfigService;

@RestController
@RequestMapping("/workflow-config")
public class WorkFlowConfigController {

	@Autowired
	private WorkFlowConfigService workFlowConfigService;

	@PostMapping("/save") 
	public ResponseEntity<Map<String, Object>> save(@RequestBody ComplaintWorkFlowDetail entity) {
		Map<String, Object> response = new HashMap<>();
		try {
			ComplaintWorkFlowDetail saved = workFlowConfigService.saveWorkflowDetail(entity);
			response.put("status", 200);
			response.put("message", "Saved Successfully");
			response.put("data", saved);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			response.put("status", 500);
			response.put("message", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@PostMapping("/list")
	public ResponseEntity<List<ComplaintWorkFlowDetail>> list() {
		return new ResponseEntity<>(workFlowConfigService.listWorkflowDetails(), HttpStatus.OK);
	}

	@PostMapping("/delete")
	public ResponseEntity<Map<String, Object>> delete(@RequestBody Map<String, Object> body) {
		Map<String, Object> response = new HashMap<>();
		try {
			Long id = Long.valueOf(body.get("id").toString());
			workFlowConfigService.deleteWorkflowDetail(id);
			response.put("status", 200);
			response.put("message", "Deleted Successfully");
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			response.put("status", 500);
			response.put("message", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@PostMapping("/loadUserOptions")
	public ResponseEntity<List<LoadOptionsDto>> loadUserOptions() {
		return new ResponseEntity<>(workFlowConfigService.loadUserOptions(), HttpStatus.OK);
	}

	@PostMapping("/loadRoleOptions")
	public ResponseEntity<List<LoadOptionsDto>> loadRoleOptions() {
		return new ResponseEntity<>(workFlowConfigService.loadRoleOptions(), HttpStatus.OK);
	}
}