package com.rytways.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.rytways.dto.GsmDestinationGroupDto;
import com.rytways.dto.GsmMoveRequest;
import com.rytways.dto.GsmSourceGroupDto;
import com.rytways.service.GsmPriceGroupMoveService;

@RestController
@RequestMapping("/gsmPriceGroupMaster")
public class GsmPriceGroupMoveController {

	@Autowired
	private GsmPriceGroupMoveService service;

	@GetMapping("/source-details/{sourceGroupId}")
	public GsmSourceGroupDto sourceDetails(@PathVariable Long sourceGroupId) {
		return service.getSourceGroupDetails(sourceGroupId);
	}

	@GetMapping("/eligible-destinations/{sourceGroupId}")
	public List<GsmDestinationGroupDto> eligibleDestinations(@PathVariable Long sourceGroupId) {
		return service.getEligibleDestinations(sourceGroupId);
	}

	@PostMapping("/validate")
	public ResponseEntity<Map<String, Object>> validate(@RequestBody GsmMoveRequest req) {
		try {
			service.validateMove(req);
			return ResponseEntity.ok(ok("Validation passed"));
		} catch (RuntimeException e) {
			return ResponseEntity.ok(fail(e.getMessage()));
		}
	}

	@PutMapping("/move")
	public ResponseEntity<Map<String, Object>> move(@RequestBody GsmMoveRequest req) {
		try {
			int moved = service.moveProducts(req);
			Map<String, Object> res = ok("Moved " + moved + " product(s) successfully");
			res.put("movedCount", moved);
			return ResponseEntity.ok(res);
		} catch (RuntimeException e) {
			return ResponseEntity.ok(fail(e.getMessage()));
		}
	}

	private Map<String, Object> ok(String message) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("success", true);
		m.put("allowed", true);
		m.put("message", message);
		return m;
	}

	private Map<String, Object> fail(String message) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("success", false);
		m.put("allowed", false);
		m.put("message", message != null ? message : "Operation failed");
		return m;
	}
}