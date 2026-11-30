package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.PurposeOfUse;

@Repository
public interface PurposeOfUseRepo extends JpaRepository<PurposeOfUse, Long>, JpaSpecificationExecutor<PurposeOfUse> {
 

}
