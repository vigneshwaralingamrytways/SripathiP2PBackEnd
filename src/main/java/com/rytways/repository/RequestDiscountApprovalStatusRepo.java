package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.RequestDiscountApprovalStatus;

@Repository
public interface RequestDiscountApprovalStatusRepo extends JpaRepository<RequestDiscountApprovalStatus, Long>{

}
