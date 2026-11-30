package com.rytways.service;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.SequenceNoForDispatch;
import com.rytways.repository.SequenceNoForDispatchRepo;

@Service
public class SequenceNoForDispatchService {

    private static final String PREFIX = "DNO";

    @Autowired
    private SequenceNoForDispatchRepo sequenceNoForDispatchRepo;
 
    public String getNextDispatchNo(LocalDate date) {
    	if (date == null) {
    	    date = LocalDate.now();
    	}
        int fyStartYear = date.getMonthValue() >= 4 ? date.getYear() : date.getYear() - 1;
        int fyEndYear = fyStartYear + 1;

        String fyStart = String.format("%02d", fyStartYear % 100);   
        String fyEnd   = String.format("%02d", fyEndYear % 100);     
        String financialYear = fyStart + "/" + fyEnd;               

        SequenceNoForDispatch seq = sequenceNoForDispatchRepo
                .findByFinancialYear(financialYear)
                .orElseGet(() -> {
                    SequenceNoForDispatch newSeq = new SequenceNoForDispatch();
                    newSeq.setFinancialYear(financialYear);
                    newSeq.setSequenceNo(0L);
                    return newSeq;
                });

        long next = seq.getSequenceNo() + 1;
        seq.setSequenceNo(next);
        sequenceNoForDispatchRepo.save(seq);

        return String.format("%s-%s-%04d", PREFIX, financialYear, next);
       
    }
}