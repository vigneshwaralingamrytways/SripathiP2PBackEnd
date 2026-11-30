package com.rytways.controller;

import java.io.UnsupportedEncodingException;

import javax.mail.MessagingException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.ScheduleQtyDTO;
import com.rytways.model.CoHdr;
import com.rytways.service.ScheduleQtyService;

@RestController
@RequestMapping("/schedule")
public class ScheduleQtyController {

	@Autowired
	private ScheduleQtyService scheduleQtyService;
	
	@PostMapping("/update")
	private ResponseEntity<CoHdr> updateScheduleQty(@RequestBody ScheduleQtyDTO scheduleQty) throws IllegalAccessException, UnsupportedEncodingException, MessagingException{
		return new ResponseEntity<CoHdr>(scheduleQtyService.updateScheduleQty(scheduleQty),HttpStatus.OK);
	}
}
