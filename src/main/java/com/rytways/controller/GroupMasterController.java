package com.rytways.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.GroupMaster;
import com.rytways.repository.GroupMasterRepository;
import com.rytways.repository.GsmPriceGroupMasterRepo;
import com.rytways.service.GroupMasterService;

@RestController
@RequestMapping("/groupMaster")
public class GroupMasterController {

	@Autowired
	private GroupMasterRepository groupMasterRepository;
	@Autowired
	private GroupMasterService groupMasterService;

	@Autowired
	private GsmPriceGroupMasterRepo gsmPriceGroupMasterRepo;

	@PostMapping("/loadOptionsDTO")
	public ResponseEntity<List<LoadOptionsDto>> getAllGroups() {
		List<LoadOptionsDto> getAllGroups = groupMasterRepository.findByActive(true).stream()
				.map(item -> new LoadOptionsDto(item.getGroupId(), item.getGroupName())).collect(Collectors.toList());
		return new ResponseEntity<List<LoadOptionsDto>>(getAllGroups, HttpStatus.OK);
	}

	@PostMapping("/loadOptionsDTOForGsmrange")
	public ResponseEntity<List<LoadOptionsDto>> loadOptionsDTOForGsmrange() {
		List<LoadOptionsDto> getAllGroups = gsmPriceGroupMasterRepo.findAll().stream()
				.map(item -> new LoadOptionsDto(item.getGroupId(), item.getGsmRange())).collect(Collectors.toList());
		return new ResponseEntity<List<LoadOptionsDto>>(getAllGroups, HttpStatus.OK);
	}
	
	@PostMapping("/searchGroups")
    public ResponseEntity<List<GroupMaster>> searchGroups(@RequestBody GroupMaster filter) {
        return new ResponseEntity<>(groupMasterService.search(filter), HttpStatus.OK);
    }

	@PostMapping("/getAllGroups")
	public ResponseEntity<List<GroupMaster>> getAllGroup() {
		return new ResponseEntity<>(groupMasterService.getAll(), HttpStatus.OK);
	}

	@PostMapping("/create")
	public ResponseEntity<?> create(@RequestBody GroupMaster groupMaster) {
		try {
			return new ResponseEntity<>(groupMasterService.create(groupMaster), HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@PostMapping("/update/{groupId}")
	public ResponseEntity<?> update(@PathVariable Long groupId, @RequestBody GroupMaster groupMaster) {
		try {
			return new ResponseEntity<>(groupMasterService.update(groupId, groupMaster), HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}
	 @PostMapping("/delete/{groupId}")
	    public ResponseEntity<?> delete(@PathVariable Long groupId) {
	        try {
	            groupMasterService.delete(groupId);
	            return new ResponseEntity<>("Deleted Successfully", HttpStatus.OK);
	        } catch (Exception e) {
	            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
	        }
	    }

}
