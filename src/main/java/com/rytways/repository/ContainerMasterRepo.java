package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ContainerMaster;

@Repository
public interface ContainerMasterRepo extends JpaRepository<ContainerMaster, Long>{

}
