package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.InvoiceMenu;
import com.rytways.service.InvoiceMenuService;

@RestController
@RequestMapping("/invoiceMenu")
public class InvoiceMenuController {

	@Autowired
	private InvoiceMenuService invoiceMenuService;
	
	@PostMapping("/getInvoiceMenu/{type1}/{type2}")
	public ResponseEntity<List<InvoiceMenu>> getInvoiceMenu(@PathVariable("type1") String type1,@PathVariable("type2") String type2){
		return new ResponseEntity<List<InvoiceMenu>>(invoiceMenuService.getInvoiceMenu(type1,type2),HttpStatus.OK);
	}
	
	
}
