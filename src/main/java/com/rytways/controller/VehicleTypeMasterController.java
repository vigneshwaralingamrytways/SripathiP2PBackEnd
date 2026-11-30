package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.VehicleTypeMaster;
import com.rytways.service.VehicleTypeMasterService;

@RestController
@RequestMapping("/vehicleTypeMaster") 
public class VehicleTypeMasterController {

    @Autowired
    private VehicleTypeMasterService vehicleTypeMasterService;

    @GetMapping("/getAll")
    public List<VehicleTypeMaster> getAll() {
        return vehicleTypeMasterService.getAll();
    }

    @GetMapping("/getById/{id}")
    public ResponseEntity<VehicleTypeMaster> getById(@PathVariable Long id) {
        VehicleTypeMaster vehicleTypeMaster = vehicleTypeMasterService.getById(id);
        if (vehicleTypeMaster == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(vehicleTypeMaster);
    }

    @PostMapping("/save")
    public VehicleTypeMaster save(@RequestBody VehicleTypeMaster vehicleTypeMaster) {
        return vehicleTypeMasterService.save(vehicleTypeMaster);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<VehicleTypeMaster> update(@PathVariable Long id, @RequestBody VehicleTypeMaster vehicleTypeMaster) {
        VehicleTypeMaster updated = vehicleTypeMasterService.update(id, vehicleTypeMaster);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!vehicleTypeMasterService.delete(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}