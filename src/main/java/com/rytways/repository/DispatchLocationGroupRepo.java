package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.DispatchLocationGroupMaster;

@Repository
public interface DispatchLocationGroupRepo extends JpaRepository<DispatchLocationGroupMaster, Long>{

}
