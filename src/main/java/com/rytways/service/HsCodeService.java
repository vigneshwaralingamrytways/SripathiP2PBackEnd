package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.HsCode;
import com.rytways.repository.HsCodeRepo;

@Service
public class HsCodeService {

	@Autowired
	private HsCodeRepo hsCodeRepo;

	public HsCode createHsCode(HsCode hsCode) {
		return hsCodeRepo.save(hsCode);
	}

	public List<HsCode> getAllHsCode() {
		return hsCodeRepo.findAll();
	}

}
