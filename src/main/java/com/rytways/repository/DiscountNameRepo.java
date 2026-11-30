package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.DiscountNameMaster;

@Repository
public interface DiscountNameRepo extends JpaRepository<DiscountNameMaster, Long>,JpaSpecificationExecutor<DiscountNameMaster>{

}
