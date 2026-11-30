package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.PriceListNameMaster;

@Repository
public interface PriceListNameRepo
		extends JpaRepository<PriceListNameMaster, Long>, JpaSpecificationExecutor<PriceListNameMaster> {

	List<PriceListNameMaster> findByRegion(String region);

}
