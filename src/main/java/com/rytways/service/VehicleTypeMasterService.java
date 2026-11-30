package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.VehicleTypeMaster;
import com.rytways.repository.VehicleTypeMasterRepo;

@Service
public class VehicleTypeMasterService {

    @Autowired
    private VehicleTypeMasterRepo vehicleTypeMasterRepo;

    public List<VehicleTypeMaster> getAll() {
        return vehicleTypeMasterRepo.findAll();
    }

    public VehicleTypeMaster getById(Long id) {
        return vehicleTypeMasterRepo.findById(id).orElse(null);
    }

    public VehicleTypeMaster save(VehicleTypeMaster vehicleTypeMaster) {
        return vehicleTypeMasterRepo.save(vehicleTypeMaster);
    }

    public VehicleTypeMaster update(Long id, VehicleTypeMaster vehicleTypeMaster) {
        VehicleTypeMaster existing = vehicleTypeMasterRepo.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }
        vehicleTypeMaster.setId(id);
        return vehicleTypeMasterRepo.save(vehicleTypeMaster);
    }

    public boolean delete(Long id) {
        if (!vehicleTypeMasterRepo.existsById(id)) {
            return false;
        }
        vehicleTypeMasterRepo.deleteById(id);
        return true;
    }
}