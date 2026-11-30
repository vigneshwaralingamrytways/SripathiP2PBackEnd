package com.rytways.service;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.SequenceNoForSo;
import com.rytways.repository.SequenceNoForSoRepo;

@Service
public class SequenceNoForSoService {

	@Autowired
	private SequenceNoForSoRepo sequenceNoForSoRepo;

	 public String getNextOrderId(LocalDate date) {
		 int year = date.getMonthValue() >= 4 ? date.getYear() : date.getYear() - 1;
	        int nextYear = year + 1;
	        
	        

//	        String fyStart = String.format("%02d", year % 100);
//	        String fyEnd = String.format("%02d", nextYear % 100);
//	        String financialYear = fyStart + fyEnd; 
	        String monthStr = String.format("%02d", date.getMonthValue());
	        String yeatStr = String.format("%02d", date.getYear() % 100);

	        SequenceNoForSo sequence = sequenceNoForSoRepo.findByFinancialYearAndMonth(yeatStr,monthStr)
	                .orElseGet(() -> {
	                	SequenceNoForSo newSeq = new SequenceNoForSo();
	                    newSeq.setFinancialYear(yeatStr);
	                    newSeq.setSequenceNo(0l);
	                    newSeq.setMonth(monthStr);
	                    return newSeq;
	                });

	        long newSequenceNo = sequence.getSequenceNo() + 1;
	        sequence.setSequenceNo(newSequenceNo);
	        sequenceNoForSoRepo.save(sequence);

	        return String.format("%s/%s-%04d", monthStr,yeatStr, newSequenceNo);
	}

//	public String getNextOrderId(String unitInput, LocalDate date) {
//		String monthStr = String.format("%02d", date.getMonthValue());
//		String yearStr = String.format("%02d", date.getYear() % 100);
//		String unit = unitInput != null ? unitInput.replaceAll("\\D+", "") : "";
//		SequenceNoForSo sequence = sequenceNoForSoRepo.findByUnitAndMonthAndYear(unit, monthStr, yearStr)
//				.orElseGet(() -> {
//					SequenceNoForSo newSeq = new SequenceNoForSo();
//					newSeq.setUnit(unit);
//					newSeq.setMonth(monthStr);
//					newSeq.setYear(yearStr);
//					newSeq.setSequenceNo(0L);
//					return newSeq;
//				});
//
//		long newSequenceNo = sequence.getSequenceNo() + 1;
//		sequence.setSequenceNo(newSequenceNo);
//		sequenceNoForSoRepo.save(sequence);
//
//		return String.format("SOC%s%s%s%04d", unit, monthStr, yearStr, newSequenceNo);
//	}
}