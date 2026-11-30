package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.PortOfDischarge;

@Repository
public interface PortOfDischargeRepo extends JpaRepository<PortOfDischarge, Long>,JpaSpecificationExecutor<PortOfDischarge> {

}
