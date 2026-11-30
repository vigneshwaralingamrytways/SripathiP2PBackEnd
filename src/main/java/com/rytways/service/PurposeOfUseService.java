package com.rytways.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.PurposeOfUse;
import com.rytways.repository.PurposeOfUseRepo;

@Service
public class PurposeOfUseService {

    @Autowired
    private PurposeOfUseRepo purposeOfUseRepo;

    public List<PurposeOfUse> getAllPurposeOfUse() {
        return purposeOfUseRepo.findAll();
    }
}