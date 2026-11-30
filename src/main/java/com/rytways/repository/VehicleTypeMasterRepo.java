package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.VehicleTypeMaster;

@Repository
public interface VehicleTypeMasterRepo extends JpaRepository<VehicleTypeMaster, Long> {
}