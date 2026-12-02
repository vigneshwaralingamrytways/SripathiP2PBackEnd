package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.DispatchStatusMaster;

@Repository
public interface DispatchStatusMasterRepo  extends JpaRepository<DispatchStatusMaster,Long>{

}
 