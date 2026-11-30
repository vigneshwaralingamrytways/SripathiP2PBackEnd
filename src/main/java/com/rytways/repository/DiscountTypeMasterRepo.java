package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.DiscountTypeMaster;

@Repository
public interface DiscountTypeMasterRepo extends JpaRepository<DiscountTypeMaster, Long>,JpaSpecificationExecutor<DiscountTypeMaster>{

}
