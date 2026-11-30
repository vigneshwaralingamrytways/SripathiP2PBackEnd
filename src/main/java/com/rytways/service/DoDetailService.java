package com.rytways.service;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.DoDetail;
import com.rytways.repository.DoDetailRepo;

@Service
public class DoDetailService {

    @Autowired
    private DoDetailRepo doDetailRepo;

    @Transactional
    public DoDetail create(DoDetail doDetail) {
        return doDetailRepo.save(doDetail);
    }

    @Transactional
    public DoDetail update(Long doDetailId, DoDetail doDetail) {
        DoDetail existing = doDetailRepo.findById(doDetailId).orElse(null);
        if (existing == null) {
            return null;
        }
        doDetail.setDoDetailId(doDetailId);
        return doDetailRepo.save(doDetail);
    }

    @Transactional
    public boolean delete(Long doDetailId) {
        if (!doDetailRepo.existsById(doDetailId)) {
            return false;
        }
        doDetailRepo.deleteById(doDetailId);
        return true;
    }

    public List<DoDetail> getAll() {
        return doDetailRepo.findAll();
    }
}