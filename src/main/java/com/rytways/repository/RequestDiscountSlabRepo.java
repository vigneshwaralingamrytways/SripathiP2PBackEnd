package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.RequestDiscountSlab;

@Repository
public interface RequestDiscountSlabRepo extends JpaRepository<RequestDiscountSlab, Long>{

	List<RequestDiscountSlab> findByRequestDiscountDetailId(Long requestDiscountDetailId);

}
