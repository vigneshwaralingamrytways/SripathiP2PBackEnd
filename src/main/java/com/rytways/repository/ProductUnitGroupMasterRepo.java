package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ProductUnitGroupMaster;

@Repository
public interface ProductUnitGroupMasterRepo extends JpaRepository<ProductUnitGroupMaster, Long>{

	Optional<ProductUnitGroupMaster> findByProductCategoryIdAndUnit(Long productCategoryId, String unit);

}

