package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.IncoTermsMaster;

@Repository
public interface IncoTermsRepo extends JpaRepository<IncoTermsMaster, Long>,JpaSpecificationExecutor<IncoTermsMaster>{

}
